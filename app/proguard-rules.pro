# SQLCipher for Android (JNI & reflection calls from native libsqlcipher.so)
-keep,includedescriptorclasses class net.zetetic.database.** { *; }
-keep,includedescriptorclasses interface net.zetetic.database.** { *; }
-keep class net.sqlcipher.** { *; }

# AndroidX Security Crypto (Tink & Shaded Protobuf)
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**
-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {
    <fields>;
    <methods>;
}
-keep class com.google.crypto.tink.shaded.protobuf.** { *; }
-dontwarn com.google.crypto.tink.shaded.protobuf.**

# Hilt + WorkManager
-keep class * extends androidx.work.ListenableWorker {
    <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class dagger.hilt.android.internal.managers.WorkerComponentManager* { *; }
-dontwarn dagger.hilt.android.internal.managers.WorkerComponentManager*
-keep interface com.finradar.android.PrefsEntryPoint { *; }

# Room
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }
