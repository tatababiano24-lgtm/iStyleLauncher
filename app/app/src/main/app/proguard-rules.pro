-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-keep public class com.istyle.launcher.MainActivity {
    public *;
}

-keep class com.istyle.launcher.AppEntry { *; }
-keep class com.istyle.launcher.DepthWallpaperTheme { *; }

-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

-keepattributes SourceFile,LineNumberTable
