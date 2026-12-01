plugins {
    alias(libs.plugins.android.application)
    // Fase 5: requiere app/google-services.json, con ese nombre exacto (D5.2)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.escom.milugar"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.escom.milugar"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    // Fase 4: lista de cajones con RecyclerView y tarjetas con CardView
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.recyclerview)
    // Fase 5: Firebase con BoM, sin versión en cada biblioteca (D5.3)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
