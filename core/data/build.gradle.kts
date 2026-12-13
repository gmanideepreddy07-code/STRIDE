plugins { alias(libs.plugins.android.library) }
android {
 namespace = "app.stride.data"
 compileSdk = 37
 defaultConfig { minSdk = 29; javaCompileOptions { annotationProcessorOptions { arguments["room.schemaLocation"] = "$projectDir/schemas" } } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies {
 implementation(project(":core:domain"))
 implementation("androidx.room:room-runtime:2.8.5")
 annotationProcessor("androidx.room:room-compiler:2.8.5")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
}
