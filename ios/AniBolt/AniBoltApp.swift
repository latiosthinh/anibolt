import SwiftUI

@main
struct AniBoltApp: App {
    var body: some Scene {
        WindowGroup {
            AniBoltRootView()
                .preferredColorScheme(.dark)
        }
    }
}

struct AniBoltRootView: View {
    @State private var activeEpisodeURL: URL?

    var body: some View {
        ZStack {
            Color(red: 0.035, green: 0.035, blue: 0.035)
                .ignoresSafeArea()

            AniBoltWebView(onOpenEpisode: { url in
                activeEpisodeURL = url
            })
            .ignoresSafeArea()
        }
        .fullScreenCover(item: $activeEpisodeURL) { url in
            EpisodePlayerView(episodeURL: url) {
                activeEpisodeURL = nil
            }
            .ignoresSafeArea()
        }
    }
}

extension URL: @retroactive Identifiable {
    public var id: String { absoluteString }
}
