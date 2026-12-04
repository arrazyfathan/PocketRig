# Keep Jetpack Glance ActionCallback implementations instantiated via reflection
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
    *;
}

# Keep RoomDatabase implementations (e.g. WorkDatabase_Impl used by Glance / WorkManager)
# R8 full mode strips default constructors unless explicitly kept
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
    *;
}
-keep class androidx.work.** { *; }
-keep class androidx.room.** { *; }

# Keep PocketRig application classes, ViewModel, services, and receivers intact
-keep class com.arrazyfathan.pocketrig.** { *; }

