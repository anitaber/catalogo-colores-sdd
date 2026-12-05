// Catálogo de Colores del Bien: un solo módulo con arquitectura hexagonal por paquetes
// (constitución, Principio IV; research R-01, R-02, R-03, R-13).
plugins {
    java
    jacoco
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.openapi.generator)
}

group = "pe.sdd"
version = "0.1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get().toInt())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(libs.spring.boot.bom))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.flyway.mysql)
    implementation(libs.jakarta.transaction.api)
    implementation(libs.jakarta.annotation.api)
    runtimeOnly(libs.mysql.connector)

    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.mysql)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.archunit.junit5)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// --- Contrato API-First (Principio II; research R-03) ---
val generatedDir = layout.buildDirectory.dir("generated/openapi")
val contractUri = file("api/openapi.yaml").toURI().toString()

openApiValidate {
    inputSpec = contractUri
}

openApiGenerate {
    generatorName = "spring"
    inputSpec = contractUri
    outputDir = generatedDir.get().asFile.absolutePath
    apiPackage = "pe.sdd.colorcatalog.infrastructure.rest.api"
    modelPackage = "pe.sdd.colorcatalog.infrastructure.rest.api.model"
    generateApiTests = false
    generateModelTests = false
    generateApiDocumentation = false
    generateModelDocumentation = false
    configOptions.putAll(
        mapOf(
            "interfaceOnly" to "true",
            "skipDefaultInterface" to "false",
            "useSpringBoot3" to "true",
            "useJakartaEe" to "true",
            "useBeanValidation" to "true",
            "performBeanValidation" to "false",
            "openApiNullable" to "false",
            "documentationProvider" to "none",
            "annotationLibrary" to "none",
            "useTags" to "true",
            "dateLibrary" to "java8",
            // Convertidores de enums generados: junto al resto del código generado.
            "configPackage" to "pe.sdd.colorcatalog.infrastructure.rest.api.configuration",
        ),
    )
}

sourceSets {
    main {
        java.srcDir(generatedDir.map { it.dir("src/main/java") })
    }
}

tasks.compileJava {
    dependsOn(tasks.openApiGenerate)
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.compileTestJava {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.check {
    dependsOn(tasks.openApiValidate)
}

// --- Pruebas y cobertura (Principio III; research R-13) ---
tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

// El código generado desde el contrato y la clase de arranque no cuentan para la cobertura.
val coverageExclusions = listOf("**/infrastructure/rest/api/**", "**/ColorCatalogApplication*")

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    classDirectories.setFrom(
        files(classDirectories.files.map { fileTree(it) { exclude(coverageExclusions) } }),
    )
    reports {
        xml.required = true
        html.required = true
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    classDirectories.setFrom(
        files(classDirectories.files.map { fileTree(it) { exclude(coverageExclusions) } }),
    )
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}

// Nombre fijo del ejecutable: el Dockerfile lo copia por esta ruta (research R-14).
tasks.bootJar {
    archiveFileName = "catalogo-colores.jar"
}
