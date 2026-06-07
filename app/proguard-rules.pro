# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep data classes
-keep class com.example.electricitybillestimator.BillRecord { *; }

# Keep database helper
-keep class com.example.electricitybillestimator.DatabaseHelper { *; }
