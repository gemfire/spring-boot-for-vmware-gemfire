/*
 * Copyright 2024-2026 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.storage.BlobId
import com.google.cloud.storage.BlobInfo
import com.google.cloud.storage.StorageOptions
import java.io.FileInputStream

buildscript {
  dependencies {
    classpath("com.google.cloud:google-cloud-storage:2.30.2")
  }
}

plugins {
  id("project-base")
  id("gemfire-repo-artifact-publishing")
  id("gemfire-artifactory")
}

description = "Spring Boot Starter for VMware GemFire"

val baseGemFireVersion = project.property("baseGemFireVersion") as String
val baseSpringVersion = project.property("baseSpringVersion") as String

publishingDetails {
  artifactName.set("spring-boot-$baseSpringVersion-gemfire-$baseGemFireVersion")
  longName.set(project.description)
  description.set(project.description)
}

dependencies {
  implementation(platform(libs.testcontainers.dependencies.bom))
  api("org.springframework.boot:spring-boot-starter")

  api(project(":spring-gemfire"))
  api(project(":spring-gemfire-autoconfigure"))

  runtimeOnly(libs.spring.shell)
}

val exportedProjects = arrayOf(
  ":spring-gemfire",
  ":spring-gemfire-actuator",
  ":spring-gemfire-actuator-autoconfigure",
  ":spring-gemfire-autoconfigure",
  ":spring-gemfire-extensions",
  ":spring-gemfire-starter",
  ":spring-gemfire-starter-logging",
  ":spring-gemfire-starter-session",
  ":spring-gemfire-starter-test"
)


val combinedJavadocClasspath = configurations.create("combinedJavadocClasspath") {
  isCanBeConsumed = false
  isCanBeResolved = true
  extendsFrom(configurations["compileClasspath"])
}

exportedProjects.filter { it != ":spring-gemfire-starter" }.forEach { projectPath ->
  dependencies.add("combinedJavadocClasspath", project(projectPath))
}
dependencies.add("combinedJavadocClasspath", libs.gemfire.core)

tasks {
  register<Javadoc>("combinedJavadoc") {
    source(exportedProjects.map { project(it).sourceSets["main"].allJava })
    title = "Spring Boot $baseSpringVersion for VMware GemFire $baseGemFireVersion Java API Reference"
    classpath = combinedJavadocClasspath
    isFailOnError = false
    setDestinationDir(file("${layout.buildDirectory}/docs/javadoc"))
  }
  register("combinedJavadocJar", Jar::class.java) {
    dependsOn(named("combinedJavadoc"))
    archiveClassifier = "javadoc"
    from(named<Javadoc>("combinedJavadoc").get().destinationDir)
  }
  register("copyJavadocsToBucket") {
    val javadocJarTask = named("combinedJavadocJar")
    dependsOn(javadocJarTask)
    doLast {
      val storage =
        StorageOptions.newBuilder().setProjectId(project.findProperty("docsGCSProject").toString()).setCredentials(
          GoogleCredentials.fromStream(FileInputStream(project.findProperty("docsGCSProjectCredentials").toString()))).build().getService()
      val javadocJarFiles = javadocJarTask.get().outputs.files
      val blobId = BlobId.of(
        project.findProperty("docsGCSBucket").toString(),
        "${publishingDetails.artifactName.get()}/${project.version}/${javadocJarFiles.singleFile.name}"
      )
      val blobInfo = BlobInfo.newBuilder(blobId).build()
      storage.createFrom(blobInfo, javadocJarFiles.singleFile.toPath())
    }
  }
}
