# Gson deserializes into these classes reflectively; keep their fields from shrinking.
-keepclassmembers class dev.matswuuu.wada.** {
    <fields>;
}
-keepclassmembers class gg.cristalix.enginex.** {
    <fields>;
}
-keepclassmembers class * {
    synthetic <methods>;
}
-keepclasseswithmembers class * {
    synthetic <methods>;
}
