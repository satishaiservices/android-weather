# Add project specific ProGuard rules here.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes SourceFile, LineNumberTable

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class in.satishyadav.vatavaranam.data.remote.dto.**$$serializer { *; }
-keepclassmembers class in.satishyadav.vatavaranam.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class in.satishyadav.vatavaranam.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
