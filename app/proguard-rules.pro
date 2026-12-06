# Add project specific ProGuard rules here.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes SourceFile, LineNumberTable

# Kotlinx Serialization (DTOs & Navigation routes)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class in.satishyadav.vatavaranam.data.remote.dto.**$$serializer { *; }
-keepclassmembers class in.satishyadav.vatavaranam.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class in.satishyadav.vatavaranam.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class in.satishyadav.vatavaranam.ui.navigation.**$$serializer { *; }
-keepclassmembers class in.satishyadav.vatavaranam.ui.navigation.** {
    *** Companion;
}

# Glance Widget ActionCallbacks & WorkManager Workers
-keep class in.satishyadav.vatavaranam.widget.** { *; }
-keep class in.satishyadav.vatavaranam.worker.** { *; }

# Retrofit & OkHttp optional platform references under R8 full mode
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
