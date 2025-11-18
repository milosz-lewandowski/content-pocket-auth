plugins {
    java
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "pl.mewash"
version = "0.0.1-SNAPSHOT"
description = "ContentPocketAuth"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("com.github.f4b6a3:ulid-creator:5.2.0")
    implementation("io.jsonwebtoken:jjwt-api:0.12.3")
    // vulnerabilities from 2.8.13 fixed in 2.8.14
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.14")

    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.3")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.3") // for JSON serialization
    runtimeOnly("org.postgresql:postgresql:42.7.3")

    compileOnly("org.projectlombok:lombok:1.18.34")

    annotationProcessor("org.projectlombok:lombok:1.18.34")
}
