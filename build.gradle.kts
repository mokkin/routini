plugins {
    alias(libs.plugins.android.application) apply false
    // Legt nur die Kotlin-Version fest; AGP 9 bringt die Kotlin-Unterstützung selbst mit.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
