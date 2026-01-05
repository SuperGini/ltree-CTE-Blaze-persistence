plugins {
    java
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.gini"
version = "0.0.1-SNAPSHOT"
description = "json-search"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

val blazePersistenceVersion = "1.6.17"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    compileOnly("org.projectlombok:lombok")
    runtimeOnly("org.postgresql:postgresql")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("io.hypersistence:hypersistence-utils-hibernate-71:3.14.1")
    implementation("com.fasterxml.jackson.module:jackson-module-jakarta-xmlbind-annotations:2.20.1")

//    blaze persistence
    implementation("com.blazebit:blaze-persistence-core-api-jakarta:$blazePersistenceVersion")
    runtimeOnly("com.blazebit:blaze-persistence-core-impl-jakarta:$blazePersistenceVersion")
    runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-7.1:$blazePersistenceVersion")

//    view support
    implementation("com.blazebit:blaze-persistence-integration-entity-view-spring-6.0:$blazePersistenceVersion")
    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta:$blazePersistenceVersion")
    implementation("com.blazebit:blaze-persistence-entity-view-impl-jakarta:$blazePersistenceVersion")
    implementation("com.blazebit:blaze-persistence-entity-view-processor-jakarta:$blazePersistenceVersion")

    //so we cna use repository interfaces just like Spring-data-JPA
    implementation("com.blazebit:blaze-persistence-integration-spring-data-4.0:$blazePersistenceVersion")

}

tasks.withType<Test> {
    useJUnitPlatform()
}
