dependencies {
    // The settings, read from caleche.yml.
    api(project(":core"))
    api(project(":core-serial"))
    implementation(libs.slf4j.api)
    // The client Core 2 speaks to Redis with.
    implementation(libs.jedis)

    testRuntimeOnly(libs.slf4j.simple)
}

tasks.test {
    // A test checks that its examples are in the tests, so that they compile.
    inputs.file("README.md").withPathSensitivity(PathSensitivity.NONE)
}
