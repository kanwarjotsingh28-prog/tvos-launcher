# Keep @JavascriptInterface methods intact if minification is enabled
-keepclassmembers class com.tvos.launcher.TvBridge {
    @android.webkit.JavascriptInterface <methods>;
}
