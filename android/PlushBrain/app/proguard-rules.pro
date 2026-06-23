# PlushBrain ProGuard rules.
# Release builds do not minify by default (see app/build.gradle.kts), so these
# rules are a safety net for when minification is enabled later.

# Keep kotlinx.serialization generated serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.robertwchen.plushbrain.** {
    *** Companion;
}
-keepclasseswithmembers class com.robertwchen.plushbrain.** {
    kotlinx.serialization.KSerializer serializer(...);
}
