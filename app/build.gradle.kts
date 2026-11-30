import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // genera el código de Room a partir de @Entity, @Dao y @Database
}

android {
    namespace = "cl.nbsm.oursour"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.nbsm.oursour"
        minSdk = 36
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Dirección del backend (api-gateway). 10.0.2.2 es el "localhost" del PC visto desde el emulador.
        // Se puede cambiar sin tocar el código con api.url=... en local.properties (p. ej. otro puerto o
        // la IP del PC para un teléfono físico).
        val local = Properties().apply {
            rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
        }
        // Al compilar también se puede pasar -Papi.url=... (tiene prioridad sobre local.properties)
        val apiUrl = (project.findProperty("api.url") as String?)
            ?: local.getProperty("api.url")
            ?: "http://10.0.2.2:8080/api/v1/"
        buildConfigField("String", "API_URL", "\"$apiUrl\"")
    }

    // Firma del APK release. La llave (.jks) y sus claves están en keystore.properties, que NO se sube
    // a GitHub (.gitignore). Sin ese archivo el release se compila sin firmar.
    val firma = Properties().apply {
        rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
    }
    signingConfigs {
        if (firma.getProperty("storeFile") != null) {
            create("release") {
                storeFile = file(firma.getProperty("storeFile"))
                storePassword = firma.getProperty("storePassword")
                keyAlias = firma.getProperty("keyAlias")
                keyPassword = firma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true // genera BuildConfig.API_URL
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // ---- Dependencias agregadas para el MVP ----
    implementation(libs.androidx.lifecycle.viewmodel.compose) // viewModel() dentro de los @Composable
    implementation(libs.androidx.compose.material.icons.extended) // íconos de Material (QR, tienda, luna/sol...)
    implementation(libs.androidx.navigation.compose)           // NavHost / NavController

    implementation(libs.androidx.room.runtime)                 // Room: base de datos local (SQLite)
    implementation(libs.androidx.room.ktx)                     // funciones suspend en los DAO
    ksp(libs.androidx.room.compiler)                           // procesador que genera los DAO

    implementation(libs.androidx.camera.camera2)               // CameraX: acceso a la cámara
    implementation(libs.androidx.camera.lifecycle)             // cámara ligada al ciclo de vida
    implementation(libs.androidx.camera.view)                  // PreviewView (vista previa)
    implementation(libs.mlkit.barcode.scanning)                // ML Kit: lee el código QR

    implementation(libs.retrofit)                              // Retrofit: llamadas al backend
    implementation(libs.retrofit.converter.gson)               // Gson: JSON <-> data class
    implementation(libs.okhttp)                                // cliente HTTP (agrega el token JWT)
}
