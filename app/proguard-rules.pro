# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.example.reelio.model.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**

# Firebase
-keep class com.google.firebase.** { *; }

# Picasso
-dontwarn com.squareup.okhttp.**
