# Custom Avatar Design

## Summary

Add custom photo avatars to GambleChat. Users can pick a photo from their gallery on the profile page. The avatar displays in the profile, top navigation bar, chat list, and chat screen. When no photo is set, a styled initials circle (first letter of nickname) is shown as fallback.

## Architecture

### Storage

- Supabase Storage bucket: `avatars` (public)
- File path: `{userId}.jpg` — one file per user, overwritten on change
- RLS: anyone can read, users can only upload/overwrite their own `{userId}.jpg`

### Flow

1. User taps avatar edit button on profile screen
2. System gallery picker opens (via peekaboo library)
3. Selected image is resized to 512x512 and compressed to JPEG at 80% quality
4. Image uploads to Supabase Storage `avatars/{userId}.jpg`
5. Public URL is saved to `users.avatar_url` column
6. UI updates everywhere via state propagation

### Display Hierarchy

1. **Avatar image** — loaded via Coil from `avatar_url`
2. **Initials fallback** — first letter of nickname in a styled circle
3. **Person icon fallback** — for edge cases where nickname is also null

## Components

### 1. Shared `AvatarImage` Composable

Single reusable component used across the app:

| Location | Size | Notes |
|----------|------|-------|
| Profile page | 120dp | With edit badge overlay (pencil icon) |
| Top navigation bar | 36dp | Replaces current heart icon |
| Chat list items | 48dp | Replaces current Person icon |
| Chat screen top bar | 44dp | Replaces current Person icon |

**Parameters:** `avatarUrl: String?`, `nickname: String?`, `size: Dp`

Handles all three fallback states internally. Uses Coil's `AsyncImage` for URL loading with crossfade transition.

### 2. Image Picking (Platform-Specific)

- **Library:** peekaboo (KMP-compatible image picker)
- **Android:** uses Activity Result API under the hood
- **iOS:** uses PHPickerViewController under the hood

### 3. Image Resizing/Compression (Platform `expect`/`actual`)

- `expect fun resizeAndCompressImage(bytes: ByteArray): ByteArray`
- **Android actual:** Bitmap decode, scale to 512x512, compress JPEG 80%
- **iOS actual:** UIImage decode, scale to 512x512, compress JPEG 0.8

### 4. Supabase Storage Migration

- Create `avatars` bucket with public access
- Storage RLS policies:
  - SELECT: allow all (public read)
  - INSERT/UPDATE: allow where `bucket_id = 'avatars' AND name = auth.uid()::text || '.jpg'`

## Styling (Stitch "Editorial Serenity")

- **Initials circle:** `primaryContainer` (#84A98C) background, white letter, Manrope Medium font
- **Corner radius:** 16dp for larger sizes (120dp, 48dp, 44dp), 12dp for smaller (36dp)
- **No borders** — tonal surface shift only per the no-line rule
- **Edit badge:** 32dp circle with `primary` (#43664D) background, white pencil icon (already exists)
- **Coil loading:** crossfade animation, placeholder shows initials fallback

## Decisions

- **Photo only, no presets** — keeps it simple, respects privacy
- **Gallery only, no camera** — lower friction, camera can be added later
- **512x512 JPEG 80%** — good quality at small file size (~50-100KB)
- **Single letter initial** — clean at all display sizes
- **Overwrite pattern** — one file per user avoids orphaned files
