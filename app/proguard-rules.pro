# Keep Hilt, Room, and Kotlinx Serialization metadata
-keepattributes *Annotation*
-keepclassmembers class * {
    @dagger.hilt.android.lifecycle.HiltViewModel <init>(...);
}
-keep class com.slate.launcher.core.model.** { *; }
