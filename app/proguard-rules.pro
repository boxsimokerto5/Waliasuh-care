# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Preserve line number information for Play Console crash symbolication with mapping.txt
# while hiding original source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep BuildConfig class name and fields accessed via reflection (SupabaseConfig, PocketBaseConfig, TopOnAdManager)
-keep class com.example.BuildConfig {
    <fields>;
}

# Moshi custom @FromJson / @ToJson adapters & codegen @JsonClass adapters
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keepnames @com.squareup.moshi.JsonClass class com.example.**
-keep class com.example.**JsonAdapter {
    <init>(...);
}
-keep class com.example.data.remote.pocketbase.PbFlexFileList { *; }
-keep class com.example.data.remote.pocketbase.PbFlexFileListAdapter { *; }
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# WorkManager worker instantiated via reflection
-keep class com.example.util.ParentPortalSyncWorker { *; }

# TopOn (AnyThink / Secmtp / ThinkUp) Core & Mediation
-keep class com.secmtp.** { *; }
-dontwarn com.secmtp.**
-keep class com.anythink.** { *; }
-dontwarn com.anythink.**
-keep class com.thinkup.** { *; }
-dontwarn com.thinkup.**
-keepattributes Exceptions, EnclosingMethod, InnerClasses, Signature, *Annotation*

# Google Advertising ID (required by TopOn, Meta, and Vungle in minified release builds)
-keep class com.google.android.gms.ads.identifier.** { *; }
-dontwarn com.google.android.gms.**

# Meta Audience Network
-keep class com.facebook.ads.** { *; }
-dontwarn com.facebook.ads.**
-keep class com.facebook.infer.annotation.** { *; }
-dontwarn com.facebook.infer.annotation.**

# Liftoff Monetize (Vungle)
-keep class com.vungle.** { *; }
-dontwarn com.vungle.**
-keep class com.iab.omid.library.vungle.** { *; }
-dontwarn com.iab.omid.library.vungle.**

# Coil & OkHttp image loading safety in minified release builds
-keep class coil.decode.** { *; }
-keep class coil.fetch.** { *; }
-keep class coil.intercept.** { *; }
-dontwarn coil.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

