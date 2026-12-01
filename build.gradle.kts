// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Fase 5: lee app/google-services.json (D5.2)
    alias(libs.plugins.google.services) apply false
}
