import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

abstract class GenerateSupabaseSecretsTask : DefaultTask() {
    @get:InputFile
    @get:Optional
    abstract val envFile: RegularFileProperty

    @get:Input
    abstract val fallbackUrl: Property<String>

    @get:Input
    abstract val fallbackKey: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val props = Properties()
        val file = envFile.orNull?.asFile
        if (file != null && file.exists()) {
            file.reader(Charsets.UTF_8).use { props.load(it) }
        }
        val supabaseUrl = (props.getProperty("SUPABASE_URL") ?: fallbackUrl.get())
            .trim()
            .removeSurrounding("\"")
        val supabaseKey = (props.getProperty("SUPABASE_PUBLISHABLE_KEY") ?: fallbackKey.get())
            .trim()
            .removeSurrounding("\"")

        val outFile = outputDir.get()
            .file("ru/ttravel/app/data/remote/SupabaseSecrets.kt")
            .asFile
        outFile.parentFile.mkdirs()
        outFile.writeText(
            """
            package ru.ttravel.app.data.remote

            internal object SupabaseSecrets {
                const val URL: String = "${supabaseUrl.replace("\"", "\\\"")}"
                const val PUBLISHABLE_KEY: String = "${supabaseKey.replace("\"", "\\\"")}"
            }
            """.trimIndent() + "\n"
        )
    }
}

val generateSupabaseSecrets = tasks.register<GenerateSupabaseSecretsTask>("generateSupabaseSecrets") {
    val rootEnv = rootProject.layout.projectDirectory.file(".env")
    if (rootEnv.asFile.exists()) {
        envFile.set(rootEnv)
    }
    fallbackUrl.set(providers.environmentVariable("SUPABASE_URL").orElse(""))
    fallbackKey.set(providers.environmentVariable("SUPABASE_PUBLISHABLE_KEY").orElse(""))
    outputDir.set(layout.buildDirectory.dir("generated/supabase/commonMain/kotlin"))
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    android {
       namespace = "ru.ttravel.app.shared"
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
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.camera.core)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
            implementation(libs.mlkit.barcode.scanning)
            implementation(libs.ktor.client.okhttp)
        }
        commonMain {
            kotlin.srcDir(generateSupabaseSecrets.flatMap { it.outputDir })
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.ui)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.uiToolingPreview)
                implementation(libs.androidx.lifecycle.viewmodelCompose)
                implementation(libs.androidx.lifecycle.runtimeCompose)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(project.dependencies.platform(libs.supabase.bom))
                implementation(libs.supabase.auth)
                implementation(libs.supabase.postgrest)
                implementation(libs.supabase.realtime)
                implementation(libs.supabase.storage)
            }
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}