import SwiftUI
import WebKit

/// Hosts the shared responsive AniBolt Web UI on iOS & iPadOS.
struct AniBoltWebView: UIViewRepresentable {
    var apiBase: String = "http://127.0.0.1:7002"
    var onOpenEpisode: (URL) -> Void

    func makeCoordinator() -> Coordinator {
        Coordinator(onOpenEpisode: onOpenEpisode)
    }

    func makeUIView(context: Context) -> WKWebView {
        let contentController = WKUserContentController()
        contentController.add(context.coordinator, name: "BoltBridge")

        let config = WKWebViewConfiguration()
        config.userContentController = contentController
        config.allowsInlineMediaPlayback = true
        config.allowsPictureInPictureMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []

        let webView = WKWebView(frame: .zero, configuration: config)
        webView.isOpaque = false
        webView.backgroundColor = UIColor(red: 0.035, green: 0.035, blue: 0.035, alpha: 1.0)
        webView.scrollView.contentInsetAdjustmentBehavior = .never
        webView.scrollView.bounces = false

        let platform = UIDevice.current.userInterfaceIdiom == .pad ? "tablet" : "phone"
        if let indexURL = Bundle.main.url(forResource: "index", withExtension: "html", subdirectory: "WebAssets") {
            var comps = URLComponents(url: indexURL, resolvingAgainstBaseURL: false)
            comps?.queryItems = [
                URLQueryItem(name: "api", value: apiBase),
                URLQueryItem(name: "platform", value: platform)
            ]
            if let finalURL = comps?.url {
                webView.loadFileURL(finalURL, allowingReadAccessTo: indexURL.deletingLastPathComponent())
            }
        }
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    final class Coordinator: NSObject, WKScriptMessageHandler {
        private let onOpenEpisode: (URL) -> Void

        init(onOpenEpisode: @escaping (URL) -> Void) {
            self.onOpenEpisode = onOpenEpisode
        }

        func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
            guard message.name == "BoltBridge",
                  let body = message.body as? [String: Any],
                  let action = body["action"] as? String,
                  action == "openEpisode",
                  let payload = body["payload"] as? [String: Any],
                  let urlString = payload["url"] as? String,
                  let url = URL(string: urlString) else { return }

            DispatchQueue.main.async {
                self.onOpenEpisode(url)
            }
        }
    }
}

/// Full-screen episode player container for iOS & iPadOS with a native close button.
struct EpisodePlayerView: View {
    let episodeURL: URL
    let onClose: () -> Void

    var body: some View {
        ZStack(alignment: .topLeading) {
            EpisodeWebView(url: episodeURL)
            Button(action: onClose) {
                Image(systemName: "xmark")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.white)
                    .padding(12)
                    .background(Color.black.opacity(0.65))
                    .clipShape(Circle())
            }
            .padding(.top, 52)
            .padding(.leading, 16)
        }
        .background(Color.black)
    }
}

private struct EpisodeWebView: UIViewRepresentable {
    let url: URL

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        config.allowsPictureInPictureMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.backgroundColor = .black
        webView.load(URLRequest(url: url))
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}
