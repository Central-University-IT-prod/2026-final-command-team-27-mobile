plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
    alias(libs.plugins.serialization)
}

kotlin {
    compilerOptions {
        optIn.add("kotlin.uuid.ExperimentalUuidApi")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

sourceSets {
    main {
        java.srcDir("generated/src/main/kotlin")
    }
}

dependencies {
    implementation(libs.ktor)
    implementation(libs.ktor.content.negotation)
    implementation(libs.ktor.json)
    implementation(libs.datetime)
    implementation(libs.serialization)
    testImplementation(libs.junit)
    testImplementation(libs.ktor.client.mock)
}
