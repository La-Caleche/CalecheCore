import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven

plugins {
    id("fr.lacaleche.caldle") apply false
}

// This project has no code of its own: published, it would be an empty jar beside the real ones.
tasks.withType<AbstractPublishToMaven>().configureEach {
    enabled = false
}

subprojects {
    apply(plugin = "fr.lacaleche.caldle")

    dependencies {
        "testImplementation"(platform(rootProject.libs.junit.bom))
        "testImplementation"(rootProject.libs.junit.jupiter)
        "testRuntimeOnly"(rootProject.libs.junit.platform.launcher)
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
