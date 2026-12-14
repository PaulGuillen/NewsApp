plugins {
    id("plugin.feature")
}

android {
    namespace = "com.devpaul.profile"
}

dependencies {
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(project(":feature:shared"))
}