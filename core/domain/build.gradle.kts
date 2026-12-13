plugins { alias(libs.plugins.kotlin.jvm) }
kotlin { compilerOptions { jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17 } }
dependencies { testImplementation(libs.junit); testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2") }
java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
