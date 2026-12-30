/*
 * Copyright 2024-2026 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

import java.util.LinkedList

plugins {
  id("java-library")
  id("idea")
  id("eclipse")
  id("commercial-repositories")
}

group = "com.vmware.gemfire"

java {
  withJavadocJar()
  withSourcesJar()
  toolchain {
    languageVersion = JavaLanguageVersion.of(8)
  }
}

tasks.named<Javadoc>("javadoc") {
  isFailOnError = false
}

val bomCatalog = extensions.getByType<VersionCatalogsExtension>().named("bom")

dependencies {
  listOf("spring-boot-bom", "spring-data-bom", "spring-framework-bom", "spring-security-bom", "spring-session-bom").forEach {
    api(platform(bomCatalog.findLibrary(it).get()))
  }
}

repositories {
  if (providers.gradleProperty("useMavenCentral").getOrElse("false").toBoolean()) {
    mavenCentral()
  }
  val additionalMavenRepoURLs = project.findProperty("additionalMavenRepoURLs").toString()
  if (!additionalMavenRepoURLs.isNullOrBlank() && additionalMavenRepoURLs.isNotEmpty()) {
    additionalMavenRepoURLs.split(",").forEach {
      project.repositories.maven {
        this.url = uri(it)
      }
    }
  }
  val listOrderedRepos = LinkedList<ArtifactRepository>()
  val values = project.repositories.asMap.values
  values.forEach { artifactRepository ->
    if (artifactRepository is MavenArtifactRepository) {
      if (artifactRepository.url.toString().startsWith("gcs:")) {
        listOrderedRepos.addFirst(artifactRepository)
      } else {
        listOrderedRepos.add(artifactRepository)
      }
    }
  }
  project.repositories.clear()
  project.repositories.addAll(listOrderedRepos)
}

configurations.all {
  resolutionStrategy.cacheChangingModulesFor(0, "minutes")
}

fun getGemFireBaseVersion(): String {
  return getBaseVersion(
    extensions.getByType<VersionCatalogsExtension>().named("libs").findVersion("gemfireVersion").get().requiredVersion
  )
}

fun getBaseVersion(version: String): String {
  val split = version.split(".")
  if (split.size < 2) {
    throw RuntimeException("version is malformed")
  }
  return "${split[0]}.${split[1]}"
}

tasks.named<Test>("test") {
  forkEvery = 1
  maxParallelForks = 1
}
