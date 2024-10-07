plugins {
    id("fr.lacaleche.caldle") version "1.2.0"
}

dependencies {
    implementation(libs.redis.client)

    implementation(libs.sentry)

    implementation(libs.mysql.connector.java)
    implementation(libs.sql.formatter)

    implementation(libs.objenesis)

    implementation(libs.log4j.core)

    compileOnlyApi(libs.commons.lang3)

    api(libs.commons.text)
    api(libs.commons.collections4)
    api(libs.commons.io)

    api(libs.guava)

    api(libs.joor)
    api(libs.reflections)

    api(libs.configurate.yaml)

    api(libs.jackson.databind)
    api(libs.jackson.core)

    api(libs.vavr)

    api(libs.cloud.core)
    api(libs.cloud.annotations)

    testImplementation(libs.joor)
    testImplementation(libs.reflections)
    testImplementation(libs.okhttp)
}
