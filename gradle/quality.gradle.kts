// Socle qualité commun aux plugins Nebulice (copie identique dans chaque repo,
// source : Hamster-docker/ci/plugin-quality, copiée par scripts/gen_ci.py) : checkstyle, JUnit 5/6, jacoco.
// Appliqué depuis build.gradle(.kts) : apply(from = "gradle/quality.gradle.kts").

apply(plugin = "checkstyle")
apply(plugin = "jacoco")

val junitVersion = "6.1.3"

configure<CheckstyleExtension> {
    toolVersion = "14.5.0"
    configDirectory.set(rootProject.layout.projectDirectory.dir("config/checkstyle"))
    isIgnoreFailures = false
    maxWarnings = 0
}

configurations.named("testImplementation") {
    // Les tests compilent contre les mêmes API que le plugin (Paper, Core…).
    extendsFrom(configurations.getByName("compileOnly"))
}

dependencies {
    "testImplementation"(platform("org.junit:junit-bom:$junitVersion"))
    "testImplementation"("org.junit.jupiter:junit-jupiter")
    "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // Un repo sans test ne doit pas échouer.
    filter { isFailOnNoMatchingTests = false }
    finalizedBy("jacocoTestReport")
}

tasks.named<JacocoReport>("jacocoTestReport") {
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}
