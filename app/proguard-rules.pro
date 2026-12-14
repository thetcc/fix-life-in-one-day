# Room Database & Entities
-keepclassmembers class * extends androidx.room.RoomDatabase {
    void <init>();
}
-keep class com.lifereset.oneday.data.local.** { *; }
-keep class com.lifereset.oneday.data.model.** { *; }

# Keep Enum values() / valueOf()
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Glance AppWidget & ActionCallback
-keep class com.lifereset.oneday.widget.** { *; }
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# BroadcastReceivers
-keep class com.lifereset.oneday.notifications.** { *; }
