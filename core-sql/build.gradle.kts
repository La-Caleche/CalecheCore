dependencies {
    api(project(":core"))
    // A parser of a platform's own is given a joor Reflect.
    api("org.jooq:joor:0.9.15")
    implementation("org.objenesis:objenesis:3.5")
    implementation(libs.jackson.databind)
    implementation(libs.slf4j.api)
    runtimeOnly(libs.mysql.connector)

    testRuntimeOnly(libs.slf4j.simple)
}

tasks.test {
    // A test checks that its examples are in the tests, so that they compile.
    inputs.file("README.md").withPathSensitivity(PathSensitivity.NONE)
}
