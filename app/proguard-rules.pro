#####################################
# Retrofit + Gson
#####################################
# Keep Retrofit interfaces
-keep interface retrofit2.** { *; }
-keep class retrofit2.** { *; }

# Keep Gson model fields (for reflection)
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepattributes Signature
-keepattributes *Annotation*

# Gson specific
-keep class sun.misc.Unsafe { *; }

#####################################
# OkHttp
#####################################
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }

#####################################
# Glide
#####################################
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.AppGlideModule
-keep public enum com.bumptech.glide.load.resource.bitmap.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-dontwarn com.bumptech.glide.**

#####################################
# Lottie
#####################################
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

#####################################
# CameraX
#####################################
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

#####################################
# MPAndroidChart
#####################################
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**

#####################################
# Firebase (via BoM)
#####################################
# General Firebase SDK
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Crashlytics
-keep class com.google.firebase.crashlytics.** { *; }
-dontwarn com.google.firebase.crashlytics.**

# Messaging
-keep class com.google.firebase.messaging.** { *; }

#####################################
# Google Play Ads (AdMob)
#####################################
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# 📢 Google Mobile Ads SDK (AdMob)
-keep public class com.google.android.gms.ads.** {
    public *;
}
-keep class com.google.android.gms.ads.nativead.** {
    public *;
}
-dontwarn com.google.android.gms.ads.**


# UMP (User Messaging Platform - Consent SDK)
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**


#####################################
# Billing
#####################################
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

#####################################
# Android Lifecycle (ViewModel, LiveData)
#####################################
-keep class androidx.lifecycle.** { *; }
-dontwarn androidx.lifecycle.**

#####################################
# AndroidX Core Components
#####################################
-keep class androidx.appcompat.** { *; }
-keep class androidx.constraintlayout.** { *; }
-keep class androidx.activity.** { *; }
-keep class androidx.work.** { *; }
-dontwarn androidx.**

#####################################
# Guava
#####################################
-keep class com.google.common.** { *; }
-dontwarn com.google.common.**

#####################################
# Multidex
#####################################
-keep class androidx.multidex.** { *; }
-dontwarn androidx.multidex.**

#####################################
# exp4j
#####################################
-keep class net.objecthunter.exp4j.** { *; }
-dontwarn net.objecthunter.exp4j.**

#####################################
# General Keep Rules
#####################################
# Keep Application class (if custom)
-keep class **.MyApplication extends android.app.Application { *; }

# Keep all native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Needed for reflection
-keepattributes *Annotation*, EnclosingMethod, InnerClasses

# Prevent obfuscation of resource identifiers
-keepclassmembers class **.R$* {
    public static <fields>;
}


-keep class com.microsoft.clarity.** { *; }
-dontwarn com.microsoft.clarity.**