package plugin

import com.android.build.gradle.BaseExtension

val dimensionName = "environment"
val legalResponsible = providers.gradleProperty("infoperu.legalResponsible").orElse("Equipo de InfoPerú").get()
val legalContactEmail = providers.gradleProperty("infoperu.legalContactEmail").orElse("").get()

project.extensions.findByType(BaseExtension::class.java)?.let { android ->
    android.apply {
        flavorDimensions(dimensionName)

        productFlavors {
            create("prod") {
                dimension = dimensionName
                versionNameSuffix = "-prod"
                versionName = "1.0.13"
                versionCode = 16
                buildConfigField("String", "VERSION_NAME", "\"$versionName\"")
                buildConfigField("String", "ENVIRONMENT", "\"prod\"")
                buildConfigField("String", "LEGAL_RESPONSIBLE", "\"${legalResponsible.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
                buildConfigField("String", "LEGAL_CONTACT_EMAIL", "\"${legalContactEmail.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
                buildConfigField("int", "VERSION_CODE", "$versionCode")
                buildConfigField("String", "BASE_URL", "\"https://infoperu-be.fly.dev\"")
                buildConfigField("String", "BASE_URL_NEWS", "\"https://newsapi.org/\"")
                buildConfigField("String", "BASE_URL_PERU", "\"https://deperu.com/api/rest/\"")
                buildConfigField("String", "BASE_URL_APIS_NET_PE", "\"https://api.apis.net.pe/\"")
                buildConfigField("String", "BASE_URL_GOOGLE_NEWS", "\"https://news.google.com/\"")
                buildConfigField("String", "BASE_URL_GDELT_PROJECT", "\"https://api.gdeltproject.org/api/v2/\"")
                buildConfigField("String", "BASE_URL_REDDIT", "\"https://www.reddit.com/\"")

            }

            create("dev") {
                dimension = dimensionName
                versionNameSuffix = "-dev"
                versionName = "1.0.0"
                versionCode = 1
                buildConfigField("String", "VERSION_NAME", "\"$versionName\"")
                buildConfigField("String", "ENVIRONMENT", "\"dev\"")
                buildConfigField("String", "LEGAL_RESPONSIBLE", "\"${legalResponsible.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
                buildConfigField("String", "LEGAL_CONTACT_EMAIL", "\"${legalContactEmail.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
                buildConfigField("int", "VERSION_CODE", "$versionCode")
                buildConfigField("String", "BASE_URL", "\"http://192.168.100.6:3000/\"")
                buildConfigField("String", "BASE_URL_NEWS", "\"https://newsapi.org/\"")
                buildConfigField("String", "BASE_URL_PERU", "\"https://deperu.com/api/rest/\"")
                buildConfigField("String", "BASE_URL_APIS_NET_PE", "\"https://api.apis.net.pe/\"")
                buildConfigField("String", "BASE_URL_GOOGLE_NEWS", "\"https://news.google.com/\"")
                buildConfigField("String", "BASE_URL_GDELT_PROJECT", "\"https://api.gdeltproject.org/api/v2/\"")
                buildConfigField("String", "BASE_URL_REDDIT", "\"https://www.reddit.com/\"")

            }
        }

    }
}
