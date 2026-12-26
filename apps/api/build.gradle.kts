plugins {
    java
    checkstyle
    pmd
    id("com.diffplug.spotless") version "8.12.0"
    id("org.springframework.boot") version "4.2.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "github.devops.course"
version = "0.0.1-SNAPSHOT"
description = "api"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

spotless {
    java {
        googleJavaFormat().aosp().reflowLongStrings(false)
        removeUnusedImports()
    }
}

checkstyle {
    toolVersion = "10.24.0"
    maxWarnings = 0
}

pmd {
    toolVersion = "7.16.0"
    ruleSets = emptyList()
    ruleSetFiles = files("config/pmd/ruleset.xml")
}

tasks.register("lint") {
    group = "verification"
    description = "Checks Java formatting, style and common defects in production and test code."
    dependsOn("spotlessCheck", "checkstyleMain", "checkstyleTest", "pmdMain", "pmdTest")
}

tasks.register("format") {
    group = "formatting"
    description = "Formats production and test Java sources."
    dependsOn("spotlessApply")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.register<Test>("unitTest") {
    group = "verification"
    description = "Runs unit tests without a database."
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        excludeTags("integration")
    }
}
