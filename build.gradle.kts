
import org.gradle.api.tasks.Copy

plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}

val prepareKotlinSources by tasks.registering(Copy::class) {
    from(
        "MainActivity.kt",
        "ElanStore.kt",
        "ReminderWorker.kt",
        "ReminderScheduler.kt",
        "OAuth.kt"
    )
    into(layout.buildDirectory.dir("generated/elan-sources"))
}

tasks.configureEach {
    if (name.startsWith("compile") && name.endsWith("Kotlin")) {
        dependsOn(prepareKotlinSources)
    }
}

android {
    namespace = "com.elan.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.elan.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        buildConfigField(
            "String",
            "SUPABASE_URL",
            "\"${project.findProperty("SUPABASE_URL") ?: ""}\""
        )

        buildConfigField(
            "String",
            "SUPABASE_ANON_KEY",
            "\"${project.findProperty("SUPABASE_ANON_KEY") ?: ""}\""
        )

        buildConfigField(
            "String",
            "ADMOB_BANNER_ID",
            "\"${project.findProperty("ADMOB_BANNER_ID") ?: "ca-app-pub-3940256099942544/9214589741"}\""
        )

        manifestPlaceholders["admobAppId"] =
            project.findProperty("ADMOB_APP_ID")
                ?: "ca-app-pub-3940256099942544~3347511713"
    }

    signingConfigs {
        create("release") {
            storeFile = file(
                project.findProperty("KEYSTORE_FILE")
                    ?: "elan-release.jks"
            )

            storePassword =
                project.findProperty("KEYSTORE_PASSWORD") as String?

            keyAlias =
                project.findProperty("KEY_ALIAS") as String?

            keyPassword =
                project.findProperty("KEY_PASSWORD") as String?
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("AndroidManifest.xml")

            java.setSrcDirs(
                listOf(
                    layout.buildDirectory.dir("generated/elan-sources")
                )
            )

            res.srcDir(
                layout.buildDirectory.dir("generated/res/elan")
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

val generateLauncherResources by tasks.registering(Copy::class) {
    from("elan-launcher.png")

    into(
        layout.buildDirectory.dir(
            "generated/res/elan/mipmap-xxxhdpi"
        )
    )

    rename {
        "ic_launcher.png"
    }
}

tasks.named("preBuild") {
    dependsOn(generateLauncherResources)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))

    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("androidx.browser:browser:1.8.0")
    implementation("androidx.core:core-ktx:1.15.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
