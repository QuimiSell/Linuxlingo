# Keep encrypted preferences and security crypto
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**

# Tink (security-crypto) referencia anotaciones que solo existen al compilar
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
