import java.util.Properties

plugins { alias(libs.plugins.android.application); alias(libs.plugins.compose.compiler); id("com.android.compose.screenshot") version "0.0.1-alpha16" apply false }
val strideConfig = Properties().apply {
    val file = rootProject.file("stride.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun configLiteral(name: String): String = "\"" + strideConfig.getProperty(name, "").replace("\\", "\\\\").replace("\"", "\\\"") + "\""
android {
    namespace = "app.stride"
    compileSdk = 37
    defaultConfig { applicationId = "app.stride.demo"; minSdk = 29; targetSdk = 37; versionCode = 21; versionName = "0.20.0-compare-preview" }
    defaultConfig {
        buildConfigField("String", "SUPABASE_URL", configLiteral("supabase.url"))
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", configLiteral("supabase.publishableKey"))
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes { release { isMinifyEnabled = false } }
}
dependencies {
    testImplementation(libs.junit)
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
