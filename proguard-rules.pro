# Nexo ProGuard Rules

# Keep Hilt
-keep class dagger.hilt.** { *; }
-keep class *_HiltModules_* { *; }
-keep class javax.inject.** { *; }
-keep class * extends java.lang.annotation.Annotation { *; }

# Keep Room entities
-keep class com.nexo.data.db.entity.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep domain models
-keep class com.nexo.domain.model.** { *; }

# General
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontnote class android.support.v4.**
