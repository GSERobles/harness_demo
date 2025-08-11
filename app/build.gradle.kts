plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("jacoco") // add this
    id("org.sonarqube") version "4.4.1.3373"
}

android {
    namespace = "com.lumston.helloharness"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.lumston.helloharness"
        minSdk = 26
        targetSdk = 35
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
        compose = true
    }
    configurations.all {
        resolutionStrategy {
            force("org.apache.commons:commons-compress:1.21")
        }
    }
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val excludes = listOf(
        "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
        "**/*Test*.*", "android/**/*.*"
    )

    // Use layout.buildDirectory to avoid buildDir deprecation
    val buildDirFile = layout.buildDirectory.asFile.get()

    val javaClasses = fileTree("$buildDirFile/intermediates/javac/debug") { exclude(excludes) }
    val kotlinClasses = fileTree("$buildDirFile/tmp/kotlin-classes/debug") { exclude(excludes) }
    classDirectories.setFrom(files(javaClasses, kotlinClasses))

    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))

    executionData.setFrom(
        fileTree(buildDirFile) {
            include(
                "jacoco/testDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"
            )
        }
    )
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
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

sonar {
    properties {
        property("sonar.projectKey", "com.lumston.helloharness")
        property("sonar.host.url", "http://localhost:9000") // or https://sonarcloud.io
        property("sonar.token", System.getenv("SONAR_TOKEN"))

        // Only include directories that actually exist
        val sourceDirs = listOf(
            "src/main/java",
            "src/main/kotlin",
            "src/main/res",
            "src/main/AndroidManifest.xml"
        ).filter { file(it).exists() }

        val testDirs = listOf(
            "src/test/java",
            "src/test/kotlin",
            "src/androidTest/java",
            "src/androidTest/kotlin"
        ).filter { file(it).exists() }

        property("sonar.sources", sourceDirs.toMutableList())
        property("sonar.tests", testDirs.toMutableList())

        property("sonar.exclusions", "**/build/**,**/R.class,**/R$*.class,**/BuildConfig.*")
        property("sonar.junit.reportPaths", "build/test-results/testDebugUnitTest")
        property("sonar.androidLint.reportPaths", "build/reports/lint-results-debug.xml")
        property("sonar.coverage.jacoco.xmlReportPaths", "build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml")
    }
}