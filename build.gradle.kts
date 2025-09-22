plugins {
	java
	id("org.springframework.boot") version "3.5.7-SNAPSHOT"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.rcs"
version = "0.0.1-SNAPSHOT"
description = "Demo project for Spring Boot"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
	maven { url = uri("https://repo.spring.io/snapshot") }
}

extra["springAiVersion"] = "1.0.2"

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.apache.camel.springboot:camel-spring-boot-starter:4.14.0")
	implementation("org.apache.camel.springboot:camel-http-starter:4.14.0")
	implementation("org.apache.camel.springboot:camel-jackson-starter:4.14.0")
	implementation("org.apache.camel.springboot:camel-timer-starter:4.14.0")
	implementation("org.springframework.ai:spring-ai-starter-model-ollama")
	implementation("com.fasterxml.jackson.core:jackson-databind")
	implementation("io.minio:minio:8.5.9")
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
	imports {
		mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
