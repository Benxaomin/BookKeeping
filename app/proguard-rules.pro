# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools.

# Keep Room entities
-keep class com.bookkeeping.data.db.entity.** { *; }

# Keep MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }
