# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.nutrisnap.**$$serializer { *; }
-keepclassmembers class com.nutrisnap.** {
    *** Companion;
}
-keepclasseswithmembers class com.nutrisnap.** {
    kotlinx.serialization.KSerializer serializer(...);
}
