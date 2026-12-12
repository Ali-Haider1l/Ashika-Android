plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
}

val productionSigning = System.getenv("ASHIKA_PRODUCTION_SIGNING") == "true"
val uploadStoreFile = System.getenv("ASHIKA_UPLOAD_STORE_FILE")
val uploadStorePassword = System.getenv("ASHIKA_UPLOAD_STORE_PASSWORD")
val uploadKeyAlias = System.getenv("ASHIKA_UPLOAD_KEY_ALIAS")
val uploadKeyPassword = System.getenv("ASHIKA_UPLOAD_KEY_PASSWORD")

if (productionSigning) {
  require(!uploadStoreFile.isNullOrBlank()) { "Missing ASHIKA_UPLOAD_STORE_FILE for production release" }
  require(!uploadStorePassword.isNullOrBlank()) { "Missing ASHIKA_UPLOAD_STORE_PASSWORD for production release" }
  require(!uploadKeyAlias.isNullOrBlank()) { "Missing ASHIKA_UPLOAD_KEY_ALIAS for production release" }
  require(!uploadKeyPassword.isNullOrBlank()) { "Missing ASHIKA_UPLOAD_KEY_PASSWORD for production release" }
}

android {
  namespace = "com.example"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.ashika.tv.android"
    minSdk = 24
    targetSdk = 36
    versionCode = 34
    versionName = "3.4.0"
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    if (productionSigning) {
      create("production") {
        storeFile = file(uploadStoreFile!!)
        storePassword = uploadStorePassword
        keyAlias = uploadKeyAlias
        keyPassword = uploadKeyPassword
      }
    }
  }

  buildTypes {
    release {
      // CI tag releases use the owner's private upload key. Untagged builds are QA-only.
      signingConfig = if (productionSigning) {
        signingConfigs.getByName("production")
      } else {
        signingConfigs.getByName("debug")
      }
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
    debug { }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.androidx.media3.exoplayer)
  implementation(libs.androidx.media3.exoplayer.hls)
  implementation(libs.androidx.media3.ui)
  implementation(libs.androidx.media3.session)
  implementation(libs.zxing.core)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.auth)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.okhttp)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}

// Ashika TV Android build 3.4.0.
