pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()

        maven {
            name = "La Calèche Private"
            url = uri("https://reposilite.lacaleche.cc/private")
            credentials {
                username = providers.gradleProperty("lc.reposilite.readonly.name").get()
                password = providers.gradleProperty("lc.reposilite.readonly.token").get()
            }
        }
    }
}
