import Shared
import SwiftUI

@main
struct IOSApp: App {
    init() {
        // Mirrors MyApp.onCreate() on Android: start Koin before any Compose
        // content is created, since the screens resolve their ViewModels from it.
        PlatformModuleKt.doInitKoinIos()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
