import dependence.*

plugins {
    id("plugin.android.lib")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.devpaul.core_data"
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(project(":core-domain"))
    implementation(project(":session"))
    implementation(libs.kotlinx.serialization.json)
    uiCoreLibsImplementation()
    retrofitImplementation()
    koinImplementation()
    datastoreImplementation()
    firebaseImplementation()
    chuckerImplementation()
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }
