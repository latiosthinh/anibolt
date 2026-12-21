# AniBolt keeps no reflection-based code; the libraries (OkHttp, Glide, Jsoup, Leanback, coroutines) ship their own rules.
# Add keep rules here only for crashes seen in the release build.

# The page calls MainActivity's bridge (window.AniBolt) by method name.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
