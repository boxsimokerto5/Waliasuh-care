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

# TopOn (AnyThink / Secmtp) Core & Mediation
-keep class com.secmtp.sdk.** { *; }
-dontwarn com.secmtp.sdk.**
-keep class com.anythink.** { *; }
-dontwarn com.anythink.**
-keepattributes EnclosingMethod, InnerClasses, Signature, *Annotation*

# Meta Audience Network
-keep class com.facebook.ads.** { *; }
-dontwarn com.facebook.ads.**

# Liftoff Monetize (Vungle)
-keep class com.vungle.ads.** { *; }
-dontwarn com.vungle.ads.**
-keep class com.iab.omid.library.vungle.** { *; }
-dontwarn com.iab.omid.library.vungle.**
