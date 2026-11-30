import Shared
import SwiftUI

@main
struct CompagnonApp: App {
    init() {
        // Firebase first (crash reports, usage statistics with consent), then the shared Koin graph (database,
        // repositories, ViewModels) before any view exists, which installs the catalog bundled in the app. The device
        // language picks the catalog locale (French, otherwise English).
        let telemetry = Telemetry.start()
        doInitKoin(
            deviceLanguage: Locale.current.identifier,
            crashReporter: telemetry.crashReporter,
            analyticsSink: telemetry.analyticsSink
        )
        FontName.verifyRegistered()
    }

    var body: some Scene {
        WindowGroup {
            Group {
                #if DEBUG
                    // `-DemoScreen card` (etc.) shows one screen with a fake state, for screenshots and design checks.
                    if let demo = DemoScreen.fromLaunchArguments() {
                        DemoScreenView(screen: demo)
                    } else {
                        RootView()
                    }
                #else
                    RootView()
                #endif
            }
            // The charter has no dark palette yet (CHARTE.md § 1): the app stays light.
            .preferredColorScheme(.light)
            .tint(Palette.basil)
        }
    }
}
