import org.gradle.testing.jacoco.plugins.JacocoTaskExtension

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    // Cobertura de las pruebas unitarias (viene con Gradle, no hay que descargar nada extra)
    jacoco
}

android {
    namespace = "com.example.corpaliv"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.corpaliv"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Mide que lineas del codigo recorren las pruebas unitarias (lo usa JaCoCo)
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    testOptions {
        unitTests.all {
            it.extensions.configure(JacocoTaskExtension::class.java) {
                isIncludeNoLocationClasses = true
                excludes = listOf("jdk.internal.*")
            }
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // Retrofit + OkHttp + Gson (consumo de los microservicios y de la API externa)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

// =====================================================================================
// JaCoCo: cobertura de las pruebas unitarias
//
//   Reporte:     gradlew reporteCobertura
//                -> app/build/reports/jacoco/reporteCobertura/html/index.html
//   Verificar:   gradlew verificarCobertura
//                -> falla si la cobertura de lineas de la logica es menor al 80%
//
// Desde Android Studio: panel Gradle (derecha) > app > Tasks > verification > reporteCobertura
// =====================================================================================

jacoco {
    toolVersion = "0.8.12"
}

// Lo que NO se mide, porque no es logica que se pruebe con pruebas unitarias (JUnit/MockK):
val exclusionesCobertura = listOf(
    // Codigo que genera Android, Room o el compilador (no lo escribimos nosotros)
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/*_Impl*.*",                 // Room genera AppDatabase_Impl y NotaDao_Impl
    "**/ComposableSingletons*.*",   // Compose
    // Interfaz (Jetpack Compose): se prueba en el dispositivo, no con pruebas unitarias
    "**/MainActivity*.*",
    "**/ui/**",
    // Infraestructura de Android: base de datos Room y SharedPreferences
    "**/data/local/AppDatabase*.*",
    "**/data/local/*Dao*.*",
    "**/data/local/Sesion*.*",
    // Configuracion de Retrofit y forma del JSON (sin logica)
    "**/data/remote/RetrofitService*.*",
    "**/data/remote/Backend*.*",
    "**/data/remote/dto/**"
)

val clasesCobertura = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
    exclude(exclusionesCobertura)
}

// Resultado de testDebugUnitTest (segun la version de Android Gradle Plugin queda en una u otra ruta)
val datosCobertura = fileTree(layout.buildDirectory) {
    include(
        "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
        "jacoco/testDebugUnitTest.exec"
    )
}

tasks.register<JacocoReport>("reporteCobertura") {
    group = "verification"
    description = "Ejecuta las pruebas unitarias y genera el reporte de cobertura (HTML y XML)."
    dependsOn("testDebugUnitTest")

    classDirectories.setFrom(clasesCobertura)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)

    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }
}

tasks.register<JacocoCoverageVerification>("verificarCobertura") {
    group = "verification"
    description = "Falla si la cobertura de lineas de la logica es menor al 80%."
    dependsOn("reporteCobertura")

    classDirectories.setFrom(clasesCobertura)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)

    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
