import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// FCL (FoldCraftLauncher, GPLv3) touch-control system, brought over for Aura's "FCL" button category.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.tungsten.fcl"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.gson)
    implementation(libs.jetbrains.annotations)
}
