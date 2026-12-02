plugins { id("com.android.application") }
android {
    namespace = "com.bitopibd.rmgsurvey"
    compileSdk = 35
    defaultConfig { applicationId = "com.bitopibd.rmgsurvey"; minSdk = 24; targetSdk = 35; versionCode = 16; versionName = "1.6.0" }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
