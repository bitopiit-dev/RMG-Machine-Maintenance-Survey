plugins { id("com.android.application") }
android {
    namespace = "com.bitopibd.rmgsurvey"
    compileSdk = 35
    defaultConfig { applicationId = "com.bitopibd.rmgsurvey"; minSdk = 24; targetSdk = 35; versionCode = 21; versionName = "1.7.4" }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
