plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.juanfelipe1104.brisa"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.github.juanfelipe1104.brisa"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.1.1"
    }
    // Only opt into local signing when credentials are provided.
    // Debug builds, IDE sync and contributors need no release keystore.
    val signingPassword = providers.environmentVariable("BRISA_STORE_PASSWORD").orNull
    if (!signingPassword.isNullOrEmpty()) {
        signingConfigs.create("localRelease") {
            val defaultStore = File(System.getProperty("user.home"), ".android/keystores/brisa-release.jks")
            storeFile = providers.environmentVariable("BRISA_KEYSTORE").orNull
                ?.let { rootProject.file(it) } ?: defaultStore
            storePassword = signingPassword
            keyAlias = providers.environmentVariable("BRISA_KEY_ALIAS").getOrElse("brisa")
            keyPassword = providers.environmentVariable("BRISA_KEY_PASSWORD").getOrElse(signingPassword)
        }
    }
    buildTypes {
        getByName("release") {
            signingConfigs.findByName("localRelease")?.let { signingConfig = it }
        }
        getByName("debug") { applicationIdSuffix = ".dev" }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    testImplementation("junit:junit:4.13.2")
}
