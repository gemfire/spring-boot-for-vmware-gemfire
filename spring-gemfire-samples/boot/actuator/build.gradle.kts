/*
 * Copyright 2024-2025 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
  id("project-base")
}

description = "Spring Geode Sample demonstrating the use of Spring Boot Actuator with Apache Geode."

dependencies {
  implementation(platform(libs.testcontainers.dependencies.bom))
  implementation(project(":spring-gemfire-starter-actuator"))
  implementation(project(":spring-gemfire-starter-test"))

  implementation("org.springframework.boot:spring-boot-starter-web")

  implementation(libs.gemfire.core)
  implementation(libs.gemfire.cq)

  testCompileOnly(libs.lombok)
  testAnnotationProcessor(libs.lombok)

  testImplementation(libs.gemfire.testcontainers)
}

tasks.getByName<Test>("test") {
  val springTestGemfireDockerImage = project.property("springTestGemfireDockerImage") as String
  systemProperty("spring.test.gemfire.docker.image", springTestGemfireDockerImage)
}

// Before running the application, start a GemFire server with a TemperatureReadings region.
tasks.register("runSample", JavaExec::class.java) {
  classpath = sourceSets["main"].runtimeClasspath
  this.mainClass = "example.app.temp.geode.client.BootGeodeClientApplication"
}
