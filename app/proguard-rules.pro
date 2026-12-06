-keepclasseswithmembernames class * {
    native <methods>;
}

-keep class com.hanzdev.nusav.NativeBridge {
    *;
}

-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keepattributes JavascriptInterface
-keepattributes *Annotation*

-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String);
    public boolean *(android.webkit.WebView, android.webkit.WebResourceRequest);
}

-keepclassmembers class * extends android.webkit.WebChromeClient {
    *;
}
