# Kotlinx Serialization (R8 Full Mode)
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.northfield.covenantiq.**$$serializer { *; }
-keepclassmembers class com.northfield.covenantiq.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.covenantiq.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & FTS Entities
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.covenantiq.data.local.** { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes EnclosingMethod
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Jetpack Glance Widgets & Quick Settings Tile
-keep class com.northfield.covenantiq.widget.** { *; }
-keep class com.northfield.covenantiq.tile.** { *; }
