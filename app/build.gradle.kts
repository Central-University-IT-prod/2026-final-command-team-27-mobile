plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.serialization)
    alias(libs.plugins.google.services)
}

kotlin {
    compilerOptions {
        optIn.add("kotlin.uuid.ExperimentalUuidApi")
    }
}

android {
    namespace = "com.prod.match"
    compileSdk {
        version = release(36)
    }
    defaultConfig {
        applicationId = "com.prod.match"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField(
            "String",
            "BASE_URL",
            "\"http://example.com:8080/\""
        )
        buildConfigField(
            "String",
            "MEDIA_BASE_URL",
            "\"http://example.com:8080/api/v1\""
        )
        buildConfigField(
            "String",
            "WS_BASE_URL",
            "\"http://example.com:8080\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.firebase.bom))


    implementation(projects.navigation)

    implementation(projects.feature.onboarding)
    implementation(projects.feature.auth.login)
    implementation(projects.feature.auth.register)
    implementation(projects.feature.form)
    implementation(projects.feature.matching)
    implementation(projects.feature.debugPanel)
    implementation(projects.feature.chats.chatlist)
    implementation(projects.feature.chats.chat)
    implementation(projects.feature.profile)
    implementation(projects.feature.meetupVerify)

    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.notifications)
    implementation(projects.apiClient)

    implementation(projects.designkit)

    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.analytics)
    implementation(libs.bundles.room)
    implementation(libs.bundles.network)
    implementation(libs.bundles.koin)
    implementation(libs.bundles.androidx)
    implementation(libs.bundles.coroutines)
    implementation(libs.datetime)
    implementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.bundles.test)
    androidTestImplementation(libs.bundles.test.androidx)
    androidTestImplementation(libs.navigation.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.bundles.androidx.debug)
}
