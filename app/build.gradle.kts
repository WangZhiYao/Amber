import com.android.build.api.dsl.ApplicationExtension
import java.util.Properties

plugins {
    id("amber.android.application")
    id("amber.serialization")
}

// Release signing material is never committed. Provide it either via environment
// variables (CI) or a git-ignored keystore.properties at the repo root (local).
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.isFile) {
        file.inputStream().use { load(it) }
    }
}

fun releaseSecret(envName: String, propertyName: String): String? =
    providers.environmentVariable(envName).orNull
        ?: keystoreProperties.getProperty(propertyName)?.takeIf { it.isNotBlank() }

val releaseKeystorePath = releaseSecret("RELEASE_KEYSTORE_PATH", "storeFile")
val releaseKeystorePassword = releaseSecret("RELEASE_KEYSTORE_PASSWORD", "storePassword")
val releaseKeyAlias = releaseSecret("RELEASE_KEY_ALIAS", "keyAlias")
val releaseKeyPassword = releaseSecret("RELEASE_KEY_PASSWORD", "keyPassword")
val releaseKeystoreFile = releaseKeystorePath?.let(rootProject::file)

if (releaseKeystoreFile != null) {
    require(releaseKeystoreFile.isFile) {
        "Release keystore not found at ${releaseKeystoreFile.absolutePath}"
    }
    require(!releaseKeystorePassword.isNullOrBlank()) {
        "RELEASE_KEYSTORE_PASSWORD or keystore.properties storePassword is required"
    }
    require(!releaseKeyAlias.isNullOrBlank()) {
        "RELEASE_KEY_ALIAS or keystore.properties keyAlias is required"
    }
    require(!releaseKeyPassword.isNullOrBlank()) {
        "RELEASE_KEY_PASSWORD or keystore.properties keyPassword is required"
    }
}

extensions.configure<ApplicationExtension> {
    if (releaseKeystoreFile != null) {
        signingConfigs {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
        buildTypes {
            getByName("release") {
                signingConfig = signingConfigs.findByName("release")
            }
        }
    }
}

dependencies {
    debugImplementation(libs.leakcanary.android)

    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)

    implementation(project(":shared:ui"))

    implementation(project(":data:device"))
    implementation(project(":data:light"))

    implementation(project(":feature:light"))
    implementation(project(":feature:clock"))
    implementation(project(":feature:settings"))

}
