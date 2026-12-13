import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "org.example.project"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.example.project"
        minSdk = 26   // el mismo que shared (la cámara lo necesita)
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// El modelo de gestos de MediaPipe (unos 8 MB) se descarga la primera vez que se compila.
val descargarModeloGestos = tasks.register("descargarModeloGestos") {
    val url = "https://storage.googleapis.com/mediapipe-models/gesture_recognizer/gesture_recognizer/float16/1/gesture_recognizer.task"
    val destino = layout.projectDirectory.file("src/main/assets/gesture_recognizer.task").asFile
    doLast {
        if (!destino.exists() || destino.length() == 0L) {
            destino.parentFile.mkdirs()
            // Se descarga a .part y se renombra al acabar: una descarga cortada no deja un modelo roto.
            val parcial = File(destino.parentFile, destino.name + ".part")
            uri(url).toURL().openStream().use { entrada ->
                parcial.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            destino.delete()
            check(parcial.renameTo(destino)) { "No se pudo guardar ${destino.path}" }
        }
    }
}
tasks.named("preBuild") { dependsOn(descargarModeloGestos) }
