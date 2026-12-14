plugins {
    id("plugin.feature")
}

android {
    namespace = "com.devpaul.auth"
}

dependencies {
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.google.identity)
    implementation(project(":feature:shared"))
}