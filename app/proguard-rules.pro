# Keep ZXing and Kotlin reflection metadata if minification is ever enabled
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
