import java.io.ByteArrayOutputStream
import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.jetbrains.kotlinx.serializer)
    alias(libs.plugins.compose.compiler)
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.e22.locker"
    compileSdk = 36


    flavorDimensions += "environment"

    productFlavors {
        create("development") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"${project.properties["BASE_URL_DEV"]}\"")
            buildConfigField("String", "NTP_URL", "\"${project.properties["NTP_URL_DEV"]}\"")
            buildConfigField("String", "emailDev", "\"${project.properties["emailDev"]}\"")
            buildConfigField("String", "passwordDev", "\"${project.properties["passwordDev"]}\"")
            buildConfigField(
                "String",
                "NETWORK_SECURITY_CONFIG",
                "\"@xml/network_security_config_dev\""
            )  // Agregado para dev
        }


        create("sandbox") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"${project.properties["BASE_URL_SANDBOX"]}\"")
            buildConfigField("String", "NTP_URL", "\"${project.properties["NTP_URL_SANDBOX"]}\"")
            buildConfigField("String", "emailDev", "\"${project.properties["emailSandbox"]}\"")
            buildConfigField(
                "String",
                "passwordDev",
                "\"${project.properties["passwordSandbox"]}\""
            )
            buildConfigField(
                "String",
                "NETWORK_SECURITY_CONFIG",
                "\"@xml/network_security_config_prod\""
            )  // Agregado para prod
        }

        create("production") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"${project.properties["BASE_URL_PROD"]}\"")
            buildConfigField("String", "NTP_URL", "\"${project.properties["NTP_URL_PROD"]}\"")
            buildConfigField("String", "emailDev", "\"${project.properties["emailProd"]}\"")
            buildConfigField("String", "passwordDev", "\"${project.properties["passwordProd"]}\"")
            buildConfigField(
                "String",
                "NETWORK_SECURITY_CONFIG",
                "\"@xml/network_security_config_prod\""
            )  // Agregado para prod
        }
    }

    signingConfigs {
        create("release") {
            enableV1Signing = true
            enableV2Signing = false
            enableV3Signing = true
            enableV4Signing = false
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            signingConfig = null
        }

        release {
            isDebuggable = false
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            signingConfig = signingConfigs.getByName("release")
        }
    }

    defaultConfig {
        applicationId = "com.e22.locker"
        minSdk = 30
        compileSdk = 36
        targetSdk = 36
        versionCode = 126//El versionCode es el código con el que vamos a identificar el apk
        versionName = "1.26"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
            
        }
        signingConfig = signingConfigs.getByName("debug")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildFeatures {
        buildConfig = true
    }


    tasks.register("printSignatureChecksum2") {
        doLast {
            val apkFile = file("production/release/app-production-release.apk")
            if (!apkFile.exists()) {
                throw GradleException("APK no encontrado en ${apkFile.absolutePath}")
            }

            val apksignerPath =
                "C:/Users/thras/AppData/Local/Android/Sdk/build-tools/35.0.0/apksigner.bat"
            val output = ByteArrayOutputStream()

            exec {
                commandLine(
                    apksignerPath, "verify", "--print-certs", apkFile.absolutePath
                )
                standardOutput = output
            }

            val result = output.toString()
            val sha256Line = result.lines().find { it.contains("SHA-256 digest:") }
                ?: throw GradleException("SHA256 digest no encontrado en el certificado")

            val sha256Hex = sha256Line
                .substringAfter("SHA-256 digest:")
                .trim()
                .replace(":", "")
                .replace(" ", "")

            val sha256Bytes = sha256Hex.chunked(2)
                .map { it.toInt(16).toByte() }
                .toByteArray()

            val base64 = Base64.getUrlEncoder().withoutPadding().encodeToString(sha256Bytes)
            println("✅ SHA256 (Base64 URL Safe): $base64")
        }
    }


}

androidComponents {
    beforeVariants { variantBuilder ->
        // Filtrar variantes de desarrollo en modo release
        val isDevelopment = variantBuilder.productFlavors.any { it.second == "development" }
        val isRelease = variantBuilder.buildType == "release"

        // Habilitar específicamente developmentRelease
        if (isDevelopment && isRelease) {
            variantBuilder.enable = true // Esta variante es válida
        } else if (isDevelopment) {
            variantBuilder.enable = true // Ignora otras combinaciones si no son válidas
        }
    }
}


dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.glance)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.androidx.webkit)



    implementation(libs.androidx.navigation.compose)
    implementation(libs.google.dagger.hilt)
    implementation(libs.google.dagger.hilt)
    ksp(libs.google.dagger.hilt.compiler)
    implementation(libs.androidx.hilt.navigation)

    implementation(libs.androidx.datastore)

    //Retrofit
    implementation(libs.retrofit)
    implementation(libs.gson)
    implementation(libs.retrofit2.kotlin.coroutines.adapter)
    implementation(libs.converter.gson)

    implementation(libs.logging.interceptor)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.lifecycle.common.java8)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.androidx.navigation.ui.ktx)

    implementation(libs.google.dagger.hilt)
    //sp ("com.google(.dagger:hilt-android-compiler:2.51.1")
    implementation(libs.androidx.hilt.navigation)

    //Knox
    //implementation(files('libs/knoxsdk.jar'))
    implementation(libs.androidx.ui.text.google.fonts)

    implementation(libs.commons.net)

    implementation(libs.java.jwt)

    implementation(libs.stripe.android)

    implementation(libs.androidx.work.runtime.ktx) // Check you have this dependency
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.core)  // or latest version
    implementation(libs.kotlinx.coroutines.android) // for Android

    implementation(libs.lazytable)

    implementation(libs.play.services.wallet)
    implementation(libs.compose)

    implementation(libs.androidx.security.crypto)
    implementation("androidx.datastore:datastore-preferences:1.2.0")

    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))
    implementation("com.google.firebase:firebase-crashlytics")
    implementation(libs.firebase.analytics)

}
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}
