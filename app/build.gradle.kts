@file:Suppress("AvoidDuplicateDependencies")

import org.sonatype.gradle.plugins.scan.ossindex.OutputFormat
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.sonatype.scan)
}

val localProperties = Properties().apply {
  val localFile = rootProject.file("local.properties")
  if (localFile.exists()) {
    load(localFile.inputStream())
  }
}

kotlin {
  jvmToolchain(25)
}
java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(25)
  }
}
android {
  namespace = "network.spiritscorp.insulincalc"
  compileSdk {
    version = release(37) {
      minorApiLevel = 2
    }
  }

  defaultConfig {
    applicationId = "network.spiritscorp.insulincalc"
    minSdk = 30
    targetSdk = 37
    versionCode = 1040100
    versionName = "1.4.1"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // The file name for the apk
  base.archivesName.set("${defaultConfig.applicationId}_v${defaultConfig.versionName}")

  lint {
    baseline = file("lint-baseline.xml")
  }
  signingConfigs {
    create("release") {
      storeFile = file(localProperties.getProperty("KEYSTORE_PATH") ?: System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks")
      storePassword = localProperties.getProperty("STORE_PASSWORD") ?: System.getenv("STORE_PASSWORD")
      keyAlias = "key0"
      keyPassword =  localProperties.getProperty("KEY_PASSWORD") ?: System.getenv("KEY_PASSWORD")
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
      buildConfigField(
        "String",
        "GEMINI_API_KEY",
        "\"MY_GEMINI_API_KEY\""
      )
    }
    debug {
      buildConfigField(
        "String",
        "GEMINI_API_KEY",
        "\"${localProperties.getProperty("GEMINI_API_KEY")}\""
      )
    }
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    animationsDisabled = true
    unitTests {
      isReturnDefaultValues = true
      isIncludeAndroidResources = true
      all {
        it.useJUnitPlatform()
        it.jvmArgs(
          "--enable-native-access=ALL-UNNAMED",
          "-XX:+EnableDynamicAgentLoading"
        )
        val jvmMajor = JavaVersion.current().majorVersion.toIntOrNull() ?: 21
        if (jvmMajor >= 24) {
          it.jvmArgs("--sun-misc-unsafe-memory-access=allow")
        }
      }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
  packaging {
    resources.excludes.add("META-INF/DEPENDENCIES")
    resources.excludes.add("META-INF/LICENSE")
    resources.excludes.add("META-INF/LICENSE.txt")
    resources.excludes.add("META-INF/LICENSE.md")
    resources.excludes.add("META-INF/NOTICE")
    resources.excludes.add("META-INF/NOTICE.txt")
    resources.excludes.add("META-INF/NOTICE.md")
  }
}

// Configure Sonatype OSS Index Audit to scan dependencies for known vulnerabilities
ossIndexAudit {
  username = localProperties.getProperty("SONATYPE_USERNAME") ?: System.getenv("SONATYPE_USERNAME")
  password = localProperties.getProperty("SONATYPE_API_KEY") ?: System.getenv("SONATYPE_API_KEY")
  outputFormat  = OutputFormat.DEPENDENCY_GRAPH
  isFailOnDetection = false
}

// Configure the Secrets Gradle Plugin to use .env and .env.spiritscorp files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.spiritscorp"
}

// Force secure versions across ALL configurations (including internal AGP/lint configurations)
configurations.configureEach {
  resolutionStrategy.eachDependency {
    if (requested.group == "com.google.guava" && requested.name == "guava") {
      useVersion(libs.versions.guava.get())
    }
    if (requested.group == "org.apache.commons") {
      if (requested.name == "commons-lang3") {
        useVersion(libs.versions.commonsLang3.get())
      } else if (requested.name == "commons-compress") {
        useVersion(libs.versions.commonsCompress.get())
      }
    }
    if (requested.group == "org.apache.httpcomponents") {
      if (requested.name == "httpclient" || requested.name == "httpmime") {
        useVersion(libs.versions.httpclient.get())
      } else if (requested.name == "httpcore") {
        useVersion(libs.versions.httpcore.get())
      }
    }
    if (requested.group == "org.bouncycastle") {
      useVersion(libs.versions.bouncycastle.get())
    }
    if (requested.group == "org.bitbucket.b_c" && requested.name == "jose4j") {
      useVersion(libs.versions.jose4j.get())
    }
    if (requested.group == "org.jdom" && requested.name == "jdom2") {
      useVersion(libs.versions.jdom2.get())
    }
  }
}

dependencies {
  // Transitive overwrite dependencies with vulnerability overrides tracked by Dependabot & Android Studio
  implementation(libs.security.guava)
  implementation(libs.security.commons.lang3)
  implementation(libs.security.commons.compress)
  implementation(libs.security.httpclient)
  implementation(libs.security.httpcore)
  implementation(libs.security.bcprov)
  implementation(libs.security.jose4j)
  implementation(libs.security.jdom2)

  // Direct used Dependencies
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.material3)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.sqlcipher.android)
  implementation(libs.converter.moshi)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit.jupiter.api)
  testImplementation(libs.junit.jupiter.params)
  testRuntimeOnly(libs.junit.platform.launcher)
  testRuntimeOnly(libs.junit.jupiter.engine)
  testRuntimeOnly(libs.junit.vintage.engine)
  testImplementation(libs.junit)
  testImplementation(libs.mockito.core)
  testImplementation(libs.mockito.inline)
  testImplementation(libs.json)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  testImplementation(libs.mockwebserver)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.espresso.intents)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}
