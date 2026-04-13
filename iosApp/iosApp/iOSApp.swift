import SwiftUI
import ComposeApp
import OneSignalFramework

class AppDelegate: NSObject, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        let oneSignalAppId = Bundle.main.object(forInfoDictionaryKey: "ONESIGNAL_APP_ID") as? String ?? ""
        OneSignal.initialize(oneSignalAppId, withLaunchOptions: launchOptions)
        OneSignal.Notifications.requestPermission({ accepted in }, fallbackToSettings: true)
        OneSignal.Notifications.addClickListener(SosNotificationClickListener())

        // Bridge OneSignal calls from Kotlin
        OneSignalBridge.shared.onLogin = { externalUserId in
            OneSignal.login(externalUserId)
        }
        OneSignalBridge.shared.onLogout = {
            OneSignal.logout()
        }
        OneSignalBridge.shared.onInitialize = { _ in
            // Already initialized in AppDelegate
        }

        return true
    }
}

class SosNotificationClickListener: NSObject, OSNotificationClickListener {
    func onClick(event: OSNotificationClickEvent) {
        let data = event.notification.additionalData ?? [:]
        guard let type = data["type"] as? String, type == "sos_chat",
              let chatId = data["chat_id"] as? String else { return }
        let otherUsername = data["other_username"] as? String ?? "Support"
        NavigationEvents.shared.emitOpenSosChat(chatId: chatId, otherUsername: otherUsername)
    }
}

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    handleDeepLink(url)
                }
        }
    }

    private func handleDeepLink(_ url: URL) {
        guard url.scheme == "steun" else { return }

        switch url.host {
        case "login-callback":
            // Supabase Auth handles the OAuth token exchange automatically
            // when the session detects the callback URL
            break
        case "sos":
            NavigationEvents.shared.emitOpenSosFinding()
        default:
            break
        }
    }
}

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
