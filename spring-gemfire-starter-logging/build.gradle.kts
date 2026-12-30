/*
 * Copyright $originalComment.match(" (\d+)", 1, "-", $today.year)2026 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
    id("project-base")
    id("gemfire-repo-artifact-publishing")
  id("gemfire-artifactory")
}
description = "Spring Boot Logging Starter for VMware GemFire"

val baseGemFireVersion = project.property("baseGemFireVersion") as String
val baseSpringVersion = project.property("baseSpringVersion") as String

publishingDetails {
    artifactName.set("spring-boot-logging-$baseSpringVersion-gemfire-$baseGemFireVersion")
    longName.set(project.description)
    description.set("Spring Boot Logging Starter for VMware GemFire with Logback as the logging provider and adaptation of Log4j to SLF4J")
}

dependencies {
  api(platform(libs.testcontainers.dependencies.bom))
  api("ch.qos.logback:logback-classic")
  api("org.apache.logging.log4j:log4j-to-slf4j")

  implementation("org.codehaus.janino:janino")
  implementation("org.springframework:spring-core")

  testImplementation(project(":spring-gemfire-starter-test"))
  testImplementation("junit:junit")
}

