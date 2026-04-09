import SwiftUI
import WidgetKit

struct SosProvider: TimelineProvider {
    func placeholder(in context: Context) -> SosEntry {
        SosEntry(date: Date())
    }

    func getSnapshot(in context: Context, completion: @escaping (SosEntry) -> Void) {
        completion(SosEntry(date: Date()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<SosEntry>) -> Void) {
        let entry = SosEntry(date: Date())
        let timeline = Timeline(entries: [entry], policy: .never)
        completion(timeline)
    }
}

struct SosEntry: TimelineEntry {
    let date: Date
}

struct SosWidgetEntryView: View {
    var entry: SosProvider.Entry

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("\u{2731}")
                .font(.system(size: 28))
                .foregroundColor(.white)

            Spacer()

            Text("SOS Support")
                .font(.system(size: 18, weight: .regular))
                .foregroundColor(.white)

            Text("IMMEDIATE INTERVENTION")
                .font(.system(size: 10, weight: .medium))
                .foregroundColor(.white.opacity(0.8))
                .tracking(1.5)
                .padding(.top, 2)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .padding(16)
        .widgetURL(URL(string: "gamblechat://sos"))
        .containerBackground(for: .widget) {
            Color(red: 0x8F / 255.0, green: 0x4C / 255.0, blue: 0x35 / 255.0)
        }
    }
}

struct SosWidget: Widget {
    let kind: String = "SosWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: SosProvider()) { entry in
            SosWidgetEntryView(entry: entry)
        }
        .configurationDisplayName("SOS Support")
        .description("Quick SOS support button for immediate help")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
