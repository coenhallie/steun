# Default Availability & Profile Toggle Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Make all users available 24/7 by default on registration, and add per-day availability toggles to the profile screen.

**Architecture:** Postgres trigger auto-creates 7 availability rows (one per DOW, 00:00–23:59) when a user is inserted into `users`. Profile screen gets a new "Availability" section with 7 day toggles. Existing data layer (model, service, repository) is already complete — only the DB trigger, UI, view model logic, and localization strings need work.

**Tech Stack:** Supabase Postgres (migration + trigger), Kotlin Multiplatform Compose, existing Supabase Kotlin SDK data layer

---

### Task 1: Database migration — auto-create default availability on registration

**Files:**
- Create: `supabase/migrations/005_default_availability.sql`

**Step 1: Write the migration**

```sql
-- Auto-create 24/7 availability for new users
CREATE OR REPLACE FUNCTION create_default_availability()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO availability_schedules (user_id, day_of_week, start_time, end_time)
    VALUES
        (NEW.id, 0, '00:00:00', '23:59:59'),
        (NEW.id, 1, '00:00:00', '23:59:59'),
        (NEW.id, 2, '00:00:00', '23:59:59'),
        (NEW.id, 3, '00:00:00', '23:59:59'),
        (NEW.id, 4, '00:00:00', '23:59:59'),
        (NEW.id, 5, '00:00:00', '23:59:59'),
        (NEW.id, 6, '00:00:00', '23:59:59');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER trg_default_availability
    AFTER INSERT ON users
    FOR EACH ROW
    EXECUTE FUNCTION create_default_availability();

-- Backfill existing users who have no availability schedules
INSERT INTO availability_schedules (user_id, day_of_week, start_time, end_time)
SELECT u.id, d.dow, '00:00:00'::TIME, '23:59:59'::TIME
FROM users u
CROSS JOIN (VALUES (0),(1),(2),(3),(4),(5),(6)) AS d(dow)
WHERE NOT EXISTS (
    SELECT 1 FROM availability_schedules a
    WHERE a.user_id = u.id AND a.day_of_week = d.dow
);
```

**Step 2: Apply the migration via Supabase MCP**

Run: `mcp__supabase__apply_migration` with project_id `kpnpbxlqxrmwsreepoew` and the SQL above, name `default_availability`.

**Step 3: Verify the backfill worked**

Run: `mcp__supabase__execute_sql` with query `SELECT count(*) FROM availability_schedules;`
Expected: 14 rows (7 per each of 2 existing users)

**Step 4: Commit**

```bash
git add supabase/migrations/005_default_availability.sql
git commit -m "feat: auto-create 24/7 availability on user registration"
```

---

### Task 2: Add localization strings for availability section

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/localization/Localization.kt`

**Step 1: Add string fields to `Strings` data class**

After the existing profile strings (after `profileSigningOut`), add:

```kotlin
// Availability
val profileAvailability: String,
val profileAvailabilityDesc: String,
val profileDaySunday: String,
val profileDayMonday: String,
val profileDayTuesday: String,
val profileDayWednesday: String,
val profileDayThursday: String,
val profileDayFriday: String,
val profileDaySaturday: String,
```

**Step 2: Add Dutch values**

In the `NL` Strings constructor, after `profileSigningOut`:

```kotlin
profileAvailability = "Beschikbaarheid",
profileAvailabilityDesc = "Kies op welke dagen je bereikbaar bent",
profileDaySunday = "Zondag",
profileDayMonday = "Maandag",
profileDayTuesday = "Dinsdag",
profileDayWednesday = "Woensdag",
profileDayThursday = "Donderdag",
profileDayFriday = "Vrijdag",
profileDaySaturday = "Zaterdag",
```

**Step 3: Add English values**

In the `EN` Strings constructor, after `profileSigningOut`:

```kotlin
profileAvailability = "Availability",
profileAvailabilityDesc = "Choose which days you're available",
profileDaySunday = "Sunday",
profileDayMonday = "Monday",
profileDayTuesday = "Tuesday",
profileDayWednesday = "Wednesday",
profileDayThursday = "Thursday",
profileDayFriday = "Friday",
profileDaySaturday = "Saturday",
```

**Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/localization/Localization.kt
git commit -m "feat: add availability localization strings (NL/EN)"
```

---

### Task 3: Add toggle availability logic to ProfileScreenModel

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt`

**Step 1: Add `toggleDayAvailability` method**

After the `signOut()` method, add:

```kotlin
fun toggleDayAvailability(dayOfWeek: Int) {
    val userId = authRepository.getCurrentUserId() ?: return
    val current = _state.value.availabilitySchedule
    val existing = current.find { it.dayOfWeek == dayOfWeek }

    val updated = if (existing != null) {
        // Remove this day
        current.filter { it.dayOfWeek != dayOfWeek }
    } else {
        // Add this day with 24/7
        current + AvailabilitySchedule(
            userId = userId,
            dayOfWeek = dayOfWeek,
            startTime = "00:00:00",
            endTime = "23:59:59",
        )
    }

    _state.value = _state.value.copy(availabilitySchedule = updated)

    screenModelScope.launch {
        try {
            userRepository.setAvailabilitySchedule(userId, updated)
        } catch (e: Exception) {
            // Revert on failure
            _state.value = _state.value.copy(
                availabilitySchedule = current,
                error = e.message ?: "Failed to update availability",
            )
        }
    }
}
```

**Step 2: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt
git commit -m "feat: add toggleDayAvailability to ProfileScreenModel"
```

---

### Task 4: Add availability section to ProfileScreen UI

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt`

**Step 1: Add the availability section**

Replace the existing `ProfileMenuItem` for "Edit Profile" (the no-op one at line ~436-441) with the availability section. Place it between the Custom Quick Tags section and the Language toggle. The section should be:

- A header row with title "Availability" and description
- 7 rows, one per day (Sun=0 through Sat=6), each with the day name and a Switch toggle
- Styled consistently with the existing profile sections (using `SurfaceContainerLow` background, `RoundedCornerShape(16.dp)`)

Add new import at top of file:
```kotlin
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
```

Replace the "Edit Profile" ProfileMenuItem block (`ProfileMenuItem(icon = Icons.Default.Edit, ...)`) with:

```kotlin
// Availability section
Column(modifier = Modifier.fillMaxWidth()) {
    Text(
        text = strings.profileAvailability,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = strings.profileAvailabilityDesc,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

Spacer(modifier = Modifier.height(16.dp))

val dayNames = listOf(
    strings.profileDaySunday,
    strings.profileDayMonday,
    strings.profileDayTuesday,
    strings.profileDayWednesday,
    strings.profileDayThursday,
    strings.profileDayFriday,
    strings.profileDaySaturday,
)

Column(
    modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(SurfaceContainerLow),
) {
    dayNames.forEachIndexed { index, dayName ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { screenModel.toggleDayAvailability(index) }
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dayName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = state.availabilitySchedule.any { it.dayOfWeek == index },
                onCheckedChange = { screenModel.toggleDayAvailability(index) },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}
```

**Step 2: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt
git commit -m "feat: add availability day toggles to profile screen"
```

---

### Task 5: Verify end-to-end

**Step 1: Verify availability_schedules are populated for existing users**

Run: `mcp__supabase__execute_sql` with `SELECT user_id, day_of_week, start_time, end_time FROM availability_schedules ORDER BY user_id, day_of_week;`
Expected: 14 rows (7 per user), all with `00:00:00`–`23:59:59`

**Step 2: Build the app**

Run: `./gradlew composeApp:assembleDebug` (or platform-appropriate build)
Expected: Build succeeds with no errors

**Step 3: Final commit (if any fixes needed)**
