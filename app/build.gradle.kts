import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val keyProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

// versionCode comes from versionName (1.2.0 -> 1_020_000) plus the commits since versionName last changed
// (up to 999). Each release outranks the one before, builds in between still install as updates, and
// rewriting history can't drop a build below an earlier release. CI checks out full history; without
// git the count is 0.
fun git(vararg args: String): String? = runCatching {
    providers.exec { commandLine("git", *args) }.standardOutput.asText.get().trim()
}.getOrNull()

val commitsSinceBump: Int = git("log", "-1", "--format=%H", "-G", "versionName = \"", "--", ":/app/build.gradle.kts")
    ?.takeIf { it.isNotEmpty() }
    ?.let { git("rev-list", "--count", "$it..HEAD")?.toIntOrNull() }
    ?: 0

fun versionCodeOf(name: String): Int {
    val (major, minor, patch) = (name.split('.').map { it.toInt() } + listOf(0, 0, 0)).take(3)
    return major * 1_000_000 + minor * 10_000 + patch * 1_000 + commitsSinceBump.coerceAtMost(999)
}

android {
    namespace = "app.cardkeep"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.cardkeep"
        minSdk = 26
        targetSdk = 36
        versionName = "1.3.0" // bump by hand for releases
        versionCode = versionCodeOf(versionName!!)
        androidResources { localeFilters += "en" }
    }

    signingConfigs {
        if (!keyProps.isEmpty) create("release") {
            storeFile = rootProject.file(keyProps.getProperty("storeFile"))
            storePassword = keyProps.getProperty("storePassword")
            keyAlias = keyProps.getProperty("keyAlias")
            keyPassword = keyProps.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            // Every phone from the last several years is arm64; this drops ~3 copies of SQLCipher.
            ndk { abiFilters += "arm64-v8a" }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            applicationIdSuffix = ".debug"
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

    lint { checkReleaseBuilds = false }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}", "/META-INF/*.version", "/kotlin/**", "/*.txt", "/DebugProbesKt.bin",
                "/META-INF/LICENSE.md", "/META-INF/NOTICE.md", "/META-INF/LICENSE", "/META-INF/NOTICE",
                // BouncyCastle's post-quantum tables (~3 MB); only PDFBox uses BC, for classic PDF encryption.
                "/org/bouncycastle/pqc/**",
            )
        }
    }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.core:core-ktx:1.17.0")
    // Installs the baseline profile (src/main/baseline-prof.txt) so startup and the stack are precompiled.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    implementation("androidx.room:room-runtime:2.7.1")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.7.1")
    implementation("net.zetetic:sqlcipher-android:4.6.1@aar")
    implementation("androidx.sqlite:sqlite-ktx:2.5.1")

    // v1.1 statement ingestion
    implementation("com.sun.mail:android-mail:1.6.7")
    implementation("com.sun.mail:android-activation:1.6.7")
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    // Card scan: on-device camera + bundled text recognition (no Play Services download, no network).
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    implementation("com.google.mlkit:text-recognition:16.0.1")

    testImplementation("junit:junit:4.13.2")
    // Desktop PDFBox (same 2.0.27 base as the Android port) so StatementProbe can read real PDFs on the JVM.
    testImplementation("org.apache.pdfbox:pdfbox:2.0.27")
}
