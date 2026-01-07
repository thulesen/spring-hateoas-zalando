plugins {
    id("java")
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.openapi.generator") version "7.17.0"
}

group = "com.thulesen"
version = "1.0.0-SNAPSHOT"
description = "Spring Boot Application showcasing customized Spring HATEOAS"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-hateoas")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.instancio:instancio-core:5.5.1")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

openApiGenerate {
    var basePackage = "com.thulesen.example.hateoas.openapi"
    generatorName.set("spring")
    inputSpec.set("${layout.projectDirectory}/openapi.yaml")
    outputDir.set("${layout.buildDirectory.get()}/generated")
    apiPackage.set("${basePackage}.api")
    invokerPackage.set("${basePackage}.invoker")
    modelPackage.set("${basePackage}.model")
    configOptions.set(
        mapOf(
            "annotationLibrary" to "none",
            "dateLibrary" to "java8",
            "documentationProvider" to "none",
            "hateoas" to "true",
            "interfaceOnly" to "true",
            "library" to "spring-boot",
            "openApiNullable" to "true",
            "performBeanValidation" to "true",
            "useBeanValidation" to "true",
            "useJakartaEe" to "true",
            "useSealed" to "true",
            "useSpringBoot3" to "true",
            "useTags" to "true",
        )
    )
}

sourceSets {
    main {
        java {
            srcDir("${openApiGenerate.outputDir.get()}/src/main/java")
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
