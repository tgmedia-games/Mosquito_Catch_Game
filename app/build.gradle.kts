plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.mueckenfangspiel"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mueckenfangspiel"
        minSdk = 24
        targetSdk = 35
        versionCode = 1433
        versionName = "v1.4.3-b3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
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
}

// Kopiert die changelog.txt und changelog_en.txt bei jedem Build automatisch in das Projekt-Hauptverzeichnis
tasks.register("syncChangelog") {
    val sourceFile = file("src/main/assets/changelog.txt")
    val destFile = rootProject.file("changelog.txt")
    val sourceFileEn = file("src/main/assets/changelog_en.txt")
    val destFileEn = rootProject.file("changelog_en.txt")
    doLast {
        if (sourceFile.exists()) {
            sourceFile.copyTo(destFile, overwrite = true)
        }
        if (sourceFileEn.exists()) {
            sourceFileEn.copyTo(destFileEn, overwrite = true)
        }
    }
}

// Koppelt den Task an den Pre-Build-Schritt
tasks.named("preBuild") {
    dependsOn("syncChangelog")
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.work:work-runtime:2.9.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}