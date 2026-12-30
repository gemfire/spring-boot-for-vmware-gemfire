/*
 * Copyright $originalComment.match(" (\d+)", 1, "-", $today.year)2026 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
  id("project-base")
  id("gemfire-repo-artifact-publishing")
  id("gemfire-artifactory")
}

description = "Spring Boot Actuator Auto-Configuration for VMware GemFire"

val baseGemFireVersion = project.property("baseGemFireVersion") as String
val baseSpringVersion = project.property("baseSpringVersion") as String

publishingDetails {
  artifactName.set("spring-boot-$baseSpringVersion-gemfire-actuator-autoconfigure-$baseGemFireVersion")
  longName.set(project.description)
  description.set(project.description)
}

dependencies {
  implementation(platform(libs.testcontainers.dependencies.bom))
    api(project(":spring-gemfire-actuator"))
    api(project(":spring-gemfire-autoconfigure"))

    compileOnly(libs.gemfire.core)
    compileOnly(libs.findbugs.jsr305)

    testImplementation(libs.gemfire.core)
    testImplementation("junit:junit")
    testImplementation("org.assertj:assertj-core")
    testImplementation(libs.mockito.core)
    testImplementation("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation(libs.spring.data.gemfire.test.framework)
    testImplementation(libs.multithreadedtc)
}

