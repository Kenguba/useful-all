# Keep Retrofit & Gson data models
-keep class asia.jpedu.mail.data.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn okio.**

# Gson generics, annotations & reflection
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses
-keepclassmembers,allowobfuscation class * {
@com.google.gson.annotations.SerializedName <fields>;
}

# Local storage, cache envelopes & active notices
-keep class asia.jpedu.mail.data.local.** { *; }
-keep class asia.jpedu.mail.data.persistence.** { *; }
-keep class asia.jpedu.mail.notification.ActiveNoticeRecord { *; }

# Enum values() / valueOf()
-keepclassmembers enum * {
public static **[] values();
public static ** valueOf(java.lang.String);
}
