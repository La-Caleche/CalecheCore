dependencies {
    api(libs.slf4j.api)
    // Reads and writes the YAML files. None of its types is in this module's API.
    implementation(libs.configurate.yaml)

    testRuntimeOnly(libs.slf4j.simple)
}

tasks.test {
    // A test checks that its examples are in the tests, so that they compile.
    inputs.file("README.md").withPathSensitivity(PathSensitivity.NONE)
}
