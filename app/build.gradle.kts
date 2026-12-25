import java.util.Properties

plugins { alias(libs.plugins.android.application); alias(libs.plugins.compose.compiler); id("com.android.compose.screenshot") version "0.0.1-alpha16" apply false }
val strideConfig = Properties().apply {
    val file = rootProject.file("stride.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun configLiteral(name: String): String = "\"" + strideConfig.getProperty(name, "").replace("\\", "\\\\").replace("\"", "\\\"") + "\""
// A copy of the example settings builds fine but can't reach the server, so never package it for people.
val placeholderConfig = strideConfig.getProperty("supabase.url", "").contains("YOUR_PROJECT")
tasks.matching { it.name == "assembleLegacy" || it.name == "assembleRelease" || it.name == "bundleRelease" }.configureEach {
    doFirst { check(!placeholderConfig) { "stride.properties still has the example server address." } }
}
val hostUiTests = providers.gradleProperty("strideUiTests").orNull == "true"
android {
    if(hostUiTests) {
        testOptions.unitTests.isIncludeAndroidResources = true
        sourceSets.getByName("test").kotlin.srcDir("src/hostTest/kotlin")
    }
    namespace = "app.stride"
    compileSdk = 37
    defaultConfig { applicationId = "app.stride.demo"; minSdk = 29; targetSdk = 37; versionCode = 54; versionName = "0.50.0-github" }
    defaultConfig {
        buildConfigField("String", "SUPABASE_URL", configLiteral("supabase.url"))
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", configLiteral("supabase.publishableKey"))
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("legacy") {
            initWith(getByName("release"))
            signingConfig=signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    if(providers.gradleProperty("strideGithub").orNull=="true") {
        sourceSets.getByName("release").manifest.srcFile("src/github/AndroidManifest.xml")
    }
}
dependencies {
    testImplementation(libs.junit)
    if(hostUiTests) {
        testImplementation("org.robolectric:robolectric:4.16")
        testImplementation(platform(libs.compose.bom))
        testImplementation("androidx.compose.ui:ui-test-junit4")
        debugImplementation("androidx.compose.ui:ui-test-manifest")
    }
    testImplementation("org.json:json:20240303")
    implementation("com.google.android.gms:play-services-auth:22.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:design-system"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.navigation.compose)
}

// Optional host-side rendering for AGP 9.4; excluded from normal APK dependencies.
if (providers.gradleProperty("strideScreenshots").orNull == "true") {
    android.experimentalProperties["android.experimental.enableScreenshotTest"] = true
    apply(plugin = "com.android.compose.screenshot")
    dependencies {
        add("screenshotTestImplementation", "com.android.tools.screenshot:screenshot-validation-api:0.0.1-alpha16")
        add("screenshotTestImplementation", platform(libs.compose.bom))
        add("screenshotTestImplementation", "androidx.compose.ui:ui-tooling")
    }
}
