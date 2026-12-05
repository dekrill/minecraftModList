import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

val modrinthApiUrl: String = sequenceOf(
    providers.gradleProperty("modrinthApiUrl").orNull,
    providers.environmentVariable("MODRINTH_API_URL").orNull,
    rootProject.file("local.properties")
        .takeIf { it.exists() }
        ?.let { file ->
            Properties().apply { file.inputStream().use(::load) }.getProperty("modrinthApiUrl")
        }
)
    .firstOrNull { !it.isNullOrBlank() }
    ?.trim()
    ?: error(
        "Не задан адрес API: добавьте modrinthApiUrl=https://api.modrinth.com/v2/ в local.properties " +
            "или передайте -PmodrinthApiUrl (можно через ORG_GRADLE_PROJECT_modrinthApiUrl / MODRINTH_API_URL)."
    )

val apiConfigDir = layout.buildDirectory.dir("generated/apiConfig/commonMain/kotlin")

val generateApiConfig = tasks.register("generateApiConfig") {
    val outputDir = apiConfigDir
    val baseUrl = if (modrinthApiUrl.endsWith("/")) modrinthApiUrl else "$modrinthApiUrl/"

    inputs.property("baseUrl", baseUrl)
    outputs.dir(outputDir)

    doLast {
        val file = outputDir.get().file("omstu/pin252t/ryazanov/data/remote/ApiConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package omstu.pin252t.ryazanov.data.remote
            |
            |internal object ApiConfig {
            |    const val BASE_URL: String = "$baseUrl"
            |}
            |
            """.trimMargin()
        )
    }
}

kotlin {
    jvm()

    js {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    android {
        namespace = "omstu.pin252t.ryazanov.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.client.okhttp)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation3.runtime)
            implementation(libs.navigation3.ui)
            implementation(libs.kotlinx.coroutinesCore)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
        }
        commonMain {
            kotlin.srcDir(apiConfigDir)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
            implementation(libs.ktor.client.js)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
    }
}

tasks.withType<KotlinCompilationTask<*>>().configureEach {
    dependsOn(generateApiConfig)
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "minecraftmodlist.shared.generated.resources"
}

composeCompiler {
    reportsDestination = layout.buildDirectory.dir("compose_compiler")
    metricsDestination = layout.buildDirectory.dir("compose_compiler")
}
