# Keep line numbers and source file for Play Console stacktrace deobfuscation
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*

# App Data Models for JSON-LD parsing
-keepclassmembers class com.justgivemetherecipe.app.model.** { *; }
