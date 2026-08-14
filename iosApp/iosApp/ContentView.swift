import Shared
import SwiftUI

struct ContentView: View {
    var body: some View {
        // Let Compose own all inset handling. Without this, SwiftUI lays the
        // controller out inside the safe area *and* TopAppBar/NavigationBar apply
        // their own window insets, so the top and bottom insets get applied twice.
        ComposeView()
            .ignoresSafeArea()
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

#Preview {
    ContentView()
}
