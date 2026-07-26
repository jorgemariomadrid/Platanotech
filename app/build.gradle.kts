plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)

}

android {
    namespace = "com.platanotech.sesion20"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.platanotech.sesion20"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation("com.google.android.material:material:1.11.0")
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation("de.hdodenhof:circleimageview:3.1.0")
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.google.android.gms:play-services-location:21.0.1")// depencecia de localizacion
    implementation("com.google.android.gms:play-services-location:21.0.1") // dependecia de google maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")   // dependecia de google maps
    implementation("org.osmdroid:osmdroid-android:6.1.16")
    implementation("androidx.exifinterface:exifinterface:1.3.6")
    dependencies {
        implementation("com.google.android.gms:play-services-auth:20.7.0")
        implementation(platform("com.google.firebase:firebase-bom:34.11.0"))
    }
}
