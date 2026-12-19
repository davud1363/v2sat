# ---------------------------------------------------------------------------
# v2sat — R8 / ProGuard rules
# ---------------------------------------------------------------------------
# Everything the app reads or writes through Gson (JSON in MMKV storage, Xray
# config generation, backup files, subscription metadata) is bound by reflection
# to field names. If R8 renames those fields, saved servers and generated core
# configs silently break. So the whole data-model packages are kept as-is.

-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*, SourceFile, LineNumberTable
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault

# ---- App data models (Gson reflection) ------------------------------------
-keep class app.sateya.v2sat.dto.** { *; }
-keep class app.sateya.v2sat.dto.entities.** { *; }
-keep class app.sateya.v2sat.fmt.** { *; }
-keepclassmembers enum app.sateya.v2sat.** { *; }

# ---- Gson -----------------------------------------------------------------
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ---- Xray core (gomobile / JNI) --------------------------------------------
# libv2ray.aar is a Go library. Its Java glue is looked up from native code by
# exact class and method name, so it must never be renamed or stripped.
-keep class go.** { *; }
-keep class libv2ray.** { *; }
-dontwarn go.**
-dontwarn libv2ray.**

# ---- hev-socks5-tunnel JNI --------------------------------------------------
# The native library registers these methods by name (see compile-hevtun.sh,
# -DPKGNAME=app/sateya/v2sat/service).
-keep class app.sateya.v2sat.service.TProxyService {
    native <methods>;
}
-keepclasseswithmembernames class * {
    native <methods>;
}

# ---- Android components declared in the manifest ---------------------------
-keep class app.sateya.v2sat.AngApplication { *; }
-keep class * extends android.app.Service
-keep class * extends android.content.BroadcastReceiver
-keep class * extends android.app.Activity

# ---- Libraries --------------------------------------------------------------
# MMKV
-keep class com.tencent.mmkv.** { *; }
# ZXing (QR)
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
# WorkManager reflection-created workers
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
# Kotlin
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**
-keep class kotlin.Metadata { *; }
# Optional deps that are referenced but not shipped
-dontwarn org.slf4j.**
-dontwarn javax.annotation.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
