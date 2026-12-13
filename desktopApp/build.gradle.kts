import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "org.example.project.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "org.example.project"
            packageVersion = "1.0.0"
        }
    }
}

// Modelos de visión para escritorio (OpenCV Zoo y OpenCV). Se descargan una vez en ~/.di-modelos.
val descargarModelos = tasks.register("descargarModelos") {
    val carpeta = File(System.getProperty("user.home"), ".di-modelos")
    val archivos = mapOf(
        "palm_detection_mediapipe_2023feb.onnx" to "https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/palm_detection_mediapipe/palm_detection_mediapipe_2023feb.onnx",
        "handpose_estimation_mediapipe_2023feb.onnx" to "https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/handpose_estimation_mediapipe/handpose_estimation_mediapipe_2023feb.onnx",
        "haarcascade_frontalface_default.xml" to "https://raw.githubusercontent.com/opencv/opencv/4.x/data/haarcascades/haarcascade_frontalface_default.xml",
        "haarcascade_smile.xml" to "https://raw.githubusercontent.com/opencv/opencv/4.x/data/haarcascades/haarcascade_smile.xml",
    )
    doLast {
        carpeta.mkdirs()
        for ((nombre, url) in archivos) {
            val destino = File(carpeta, nombre)
            if (!destino.exists() || destino.length() == 0L) {
                // Se descarga a un archivo .part y solo al terminar se renombra:
                // si la descarga se corta, no queda un modelo a medias que parezca bueno.
                val parcial = File(carpeta, "$nombre.part")
                uri(url).toURL().openStream().use { entrada -> parcial.outputStream().use { entrada.copyTo(it) } }
                destino.delete()
                check(parcial.renameTo(destino)) { "No se pudo guardar ${destino.path}" }
            }
        }
    }
}
tasks.named("compileKotlin") { dependsOn(descargarModelos) }
