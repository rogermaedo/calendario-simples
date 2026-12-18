import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.baselineprofile)
}

// Assinatura de release: lida de keystore.properties (fora do controle de versão).
// Sem esse arquivo, o build release é assinado com a chave de debug, apenas para testes locais.
val keystoreFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply { if (keystoreFile.exists()) keystoreFile.inputStream().use { load(it) } }

android {
    namespace = "br.com.maedodeam.calendariosimples"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "br.com.maedodeam.calendariosimples"
        minSdk = 26 // java.time nativo sem desugaring
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = false
        resValues = false
    }

    packaging {
        resources.excludes += setOf(
            "META-INF/*.version",
            "META-INF/**/*.kotlin_module",
            "kotlin/**",
            "DebugProbesKt.bin",
        )
    }

    dependenciesInfo {
        // Não embutir no APK/AAB o bloco de metadados de dependências (só é lido pelo Google Play).
        includeInApk = false
        includeInBundle = false
    }

    lint {
        abortOnError = true
        warningsAsErrors = false
        checkReleaseBuilds = true
        // UseKtx sugere SharedPreferences.edit {} da core-ktx; não vale uma dependência direta a mais.
        disable += "UseKtx"
    }

    testOptions {
        unitTests.isReturnDefaultValues = false
    }
}

baselineProfile {
    // O perfil é gerado no módulo :benchmark e versionado em src/main/generated.
    automaticGenerationDuringBuild = false
    saveInSrc = true
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.profileinstaller)
    "baselineProfile"(project(":benchmark"))

    testImplementation(libs.junit)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Verificação de privacidade: o manifesto final (após o merge das bibliotecas) não pode
// declarar nenhuma permissão. Executada automaticamente em `check`.
val verifyReleaseManifest = tasks.register("verifyReleaseManifest") {
    group = "verification"
    description = "Falha se o manifesto release mesclado contiver uses-permission."
    val manifest = layout.buildDirectory.file("intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml")
    dependsOn("processReleaseMainManifest")
    inputs.file(manifest)
    doLast {
        val text = manifest.get().asFile.readText()
        val found = Regex("<uses-permission[^>]*android:name=\"([^\"]+)\"").findAll(text).map { it.groupValues[1] }.toList()
        check(found.isEmpty()) { "Permissões encontradas no manifesto final: $found" }
        check(!text.contains("android.permission.INTERNET")) { "INTERNET encontrada no manifesto final" }
        println("Manifesto release sem permissões: OK")
    }
}
tasks.named("check") { dependsOn(verifyReleaseManifest) }
