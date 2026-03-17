plugins {
    java
    id("org.springframework.boot") version "3.5.11"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.liquibase.gradle") version "2.2.2"
    id("nu.studer.jooq") version "9.0"
}

group = "br.com.pix-gatelayer-adapter"
version = "0.0.1-SNAPSHOT"
description = "pix-gatelayer-adapter"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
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

val jooqVersion = "3.19.30"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.jooq:jooq:$jooqVersion")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.redisson:redisson-spring-boot-starter:3.27.0")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("com.jayway.jsonpath:json-path:3.0.0")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0")
    compileOnly("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("org.postgresql:postgresql")
    liquibaseRuntime("org.liquibase:liquibase-core")
    liquibaseRuntime("org.postgresql:postgresql")
    liquibaseRuntime("info.picocli:picocli:4.7.5")
    liquibaseRuntime(sourceSets.main.get().output)
    jooqGenerator("org.jooq:jooq-meta:$jooqVersion")
    jooqGenerator("org.jooq:jooq-codegen:$jooqVersion")
    jooqGenerator("org.postgresql:postgresql")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-core")
    testImplementation("org.mockito:mockito-junit-jupiter")
    testImplementation("org.wiremock:wiremock-standalone:3.5.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

liquibase {
    activities.register("main") {
        arguments = mapOf(
            "changelogFile" to "src/main/resources/db/changelog/db.changelog-master.yaml",
            "url" to "jdbc:postgresql://localhost:5432/pixgatelayer",
            "username" to "basa",
            "password" to "pixgatelayer",
            "driver" to "org.postgresql.Driver"
        )
        runList = "main"
    }
}

jooq {
    configurations {

        create("main") {

            generateSchemaSourceOnCompilation.set(false)

            jooqConfiguration.apply {

                jdbc.apply {
                    driver = "org.postgresql.Driver"
                    url = "jdbc:postgresql://localhost:5432/pixgatelayer"
                    user = "basa"
                    password = "pixgatelayer"
                }

                generator.apply {

                    name = "org.jooq.codegen.DefaultGenerator"

                    database.apply {
                        name = "org.jooq.meta.postgres.PostgresDatabase"
                        inputSchema = "public"
                        excludes = "databasechangelog|databasechangeloglock"
                    }

                    generate.apply {
                        isRecords = true
                        isImmutablePojos = true
                        isFluentSetters = true
                    }

                    target.apply {
                        packageName = "com.gustavo.generated.jooq"
                        directory = "build/generated-src/jooq"
                    }
                }
            }
        }
    }
}

sourceSets.main {
    java.srcDir("build/generated-src/jooq")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
