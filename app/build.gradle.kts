plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.protobuf)
    id("org.jetbrains.kotlin.kapt") /**

“plugin is already on the classpath with an unknown version”, because the Kotlin plugin
already brings kapt. So you cannot apply kapt with a version alias — it must be applied
without version. Use plain id, no alias. And in libs.versions.toml, remove this block:

kotlin-kapt = { id = "org.jetbrains.kotlin.kapt", version.ref = "kotlin" }

Why is that?

- kotlin {} plugins (android, jvm, multiplatform, kapt) are all shipped together.

- Only org.jetbrains.kotlin.android and org.jetbrains.kotlin.plugin.* (compose, serialization)
need version alignment.

- kapt is always applied using just id("org.jetbrains.kotlin.kapt").

 **/
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.google.services)
}

tasks.register("checkNoDirectAndroidLogs") {
    group = "verification"
    description = "Fails if android.util.Log is used directly outside AppLogger."
    doLast {
        val srcRoot = file("src/main/java")
        if (!srcRoot.exists()) return@doLast

        val forbiddenFiles = srcRoot
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filterNot { it.invariantSeparatorsPath.endsWith("com/shary/app/utils/log/AppLogger.kt") }
            .filterNot { it.name.endsWith(".disabled") }
            .toList()

        val regex = Regex("""\b(android\.util\.)?Log\.(d|i|w|e|v)\(""")
        val violations = mutableListOf<String>()

        forbiddenFiles.forEach { file ->
            file.readLines().forEachIndexed { index, line ->
                if (regex.containsMatchIn(line)) {
                    violations += "${file.relativeTo(projectDir).invariantSeparatorsPath}:${index + 1}: ${line.trim()}"
                }
            }
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "Direct Log.* usage is forbidden outside AppLogger.\n" +
                        violations.joinToString("\n")
            )
        }
    }
}

tasks.named("check").configure {
    dependsOn("checkNoDirectAndroidLogs")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}"
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") { option("lite") }
            }
        }
    }
}

android {
    namespace = "com.shary.app"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.shary.app"
        minSdk = 26
        //noinspection EditedTargetSdkVersion
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "channel"
    productFlavors {
        create("standard") {
            dimension = "channel"
        }
        create("lab") {
            dimension = "channel"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            buildConfigField(
                "String",
                "FIREBASE_BASE_URL",
                "\"https://europe-southwest1-shary-21b61.cloudfunctions.net\""
            )
            buildConfigField(
                "String",
                "SHARY_MCP_BASE_URL",
                "\"https://shary-21b61.web.app/mcp\""
            )
        }
        release {
            buildConfigField(
                "String",
                "FIREBASE_BASE_URL",
                "\"https://europe-southwest1-shary-21b61.cloudfunctions.net\""
            )
            buildConfigField(
                "String",
                "SHARY_MCP_BASE_URL",
                "\"https://shary-21b61.web.app/mcp\""
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
        // Robolectric + Compose UI tests need merged resources and the debug manifest.
        unitTests.isIncludeAndroidResources = true
        unitTests.all { test ->
            // Robolectric native graphics keeps a full Skia surface per capture.
            test.maxHeapSize = "1536m"
            test.systemProperty("robolectric.logging", "stdout")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/NOTICE.md",
                "META-INF/LICENSE.md",
                "META-INF/LICENSE",
                "META-INF/NOTICE"
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    // Firebase (versions managed by the BOM)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.appcheck.debug)
    implementation(libs.firebase.appcheck.playintegrity)

    // Core AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.work.runtime.ktx)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.ui.text.google.fonts)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.navigation.runtime.ktx)

    // Hilt & DI
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Data & Storage
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.core)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.security.crypto)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.protobuf.javalite)

    // Networking
    // Direct OkHttp dependency is required for direct use of okhttp3.Request
    implementation(libs.okhttp) // Use the latest stable version
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.play.services)

    // Other
    implementation(libs.bcprov.jdk15to18)
    //implementation(libs.android.mail)
    //implementation(libs.android.activation)
    implementation(libs.material)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    // JVM screenshot + semantics harness (test-only; no production dependencies).
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

androidComponents {
    beforeVariants { variantBuilder ->
        if (variantBuilder.productFlavors.any { it.second == "lab" } &&
            variantBuilder.buildType == "release"
        ) {
            variantBuilder.enable = false
        }
    }
}

// Flavor-independent aliases for the narrow compile/lint commands used in docs.
tasks.register("compileDebugKotlin") {
    group = "build"
    dependsOn("compileStandardDebugKotlin", "compileLabDebugKotlin")
}
tasks.register("compileDebugAndroidTestKotlin") {
    group = "build"
    dependsOn("compileStandardDebugAndroidTestKotlin", "compileLabDebugAndroidTestKotlin")
}
tasks.register("lintDebug") {
    group = "verification"
    dependsOn("lintStandardDebug", "lintLabDebug")
}
