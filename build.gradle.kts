// Top-level build file where you can add configuration options common to all subprojects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.google.services) apply false
}

// ── API Client Code Generation ──────────────────────────────────────────────

fun downloadIfMissing(dest: File, url: String) {
    if (!dest.exists()) {
        dest.parentFile.mkdirs()
        logger.lifecycle("Downloading $url …")
        java.net.URI(url).toURL().openStream().use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
    }
}

tasks.register<JavaExec>("generateApiClient") {
    group = "codegen"
    description = "Generate API client from OpenAPI spec"

    val openApiGeneratorCfg = configurations.detachedConfiguration(
        dependencies.create(libs.generator.get())
    )
    openApiGeneratorCfg.attributes {
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.SHADOWED))
    }

    classpath = openApiGeneratorCfg
    mainClass.set("org.openapitools.codegen.OpenAPIGenerator")

    args(
        "generate",
        "-i", "$rootDir/openapi.yml",
        "-g", "kotlin",
        "-o", "$rootDir/api_client/generated",
        "--library=jvm-ktor",
        "--package-name=com.prod.data.remote.generated",
        "-t", "$rootDir/templates",
        "--global-property", "apiTests=false,modelTests=false",
        "--additional-properties=serializationLibrary=kotlinx_serialization," +
                "enumPropertyNaming=UPPERCASE," +
                "sortModelPropertiesByRequiredFlag=true," +
                "sortParamsByRequiredFlag=true," +
                "dateLibrary=kotlinx-datetime," +
                "groupId=com.prod," +
                "artifactId=api-client",
        "--type-mappings=DateTime=Instant,date=LocalDate,date-time=Instant,UUID=Uuid",
        "--import-mappings=Instant=kotlin.time.Instant," +
                "LocalDate=kotlinx.datetime.LocalDate," +
                "Uuid=kotlin.uuid.Uuid"
    )

    finalizedBy("formatApiClient")
}

tasks.register<JavaExec>("formatApiClient") {
    group = "codegen"
    description = "Format generated API client code with ktlint"

    val ktlintCfg = configurations.detachedConfiguration(
        dependencies.create(libs.ktlint.get())
    )
    ktlintCfg.attributes {
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.SHADOWED))
    }

    classpath = ktlintCfg
    mainClass.set("com.pinterest.ktlint.Main")
    args("--format", "$rootDir/api_client/generated/src/main/kotlin/**/*.kt")
    isIgnoreExitValue = true
}