import java.util.Properties

plugins { id("com.android.application") }

// Release signing: always use the fixed release keystore so updates install
// over previous versions without a package conflict. The keystore and its
// passwords live outside the repo in workspace/tools/rmg-survey-signing.properties.
val signingPropsFile = rootProject.file("../../tools/rmg-survey-signing.properties")
val releaseSigningProps: Properties? = if (signingPropsFile.exists()) {
    Properties().apply { signingPropsFile.inputStream().use { load(it) } }
} else {
    null
}

android {
    namespace = "com.bitopibd.rmgsurvey"
    compileSdk = 35
    defaultConfig { applicationId = "com.bitopibd.rmgsurvey"; minSdk = 24; targetSdk = 35; versionCode = 24; versionName = "1.7.7" }
    signingConfigs {
        releaseSigningProps?.let { props ->
            create("release") {
                val keystorePath = props.getProperty("keystore")
                storeFile = if (java.io.File(keystorePath).isAbsolute) {
                    java.io.File(keystorePath)
                } else {
                    java.io.File(signingPropsFile.parentFile, keystorePath)
                }
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("alias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            releaseSigningProps?.let {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
