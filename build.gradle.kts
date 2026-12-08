plugins {
    kotlin("jvm") version "2.1.10"
}

version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation(kotlin("stdlib"))
    // CHelper's tester, checkers and task model; the plugin keeps this jar up to date
    val chelperRuntime = file("lib/chelper-runtime.jar")
    if (chelperRuntime.exists()) {
        implementation(files(chelperRuntime))
    }
}

tasks.test {
    useJUnitPlatform()
    // archived tasks keep their tests as files next to the test classes: editing or deleting one reruns the tests
    inputs.files(fileTree("src/test/kotlin"))
}
kotlin {
    jvmToolchain(17)
}