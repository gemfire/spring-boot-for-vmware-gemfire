/*
 * Copyright 2024-2026 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

pluginManagement {
  repositories {
    if (providers.gradleProperty("useMavenLocal").getOrElse("false").toBoolean()) {
      mavenLocal()
    }
    val repositoryConfigFilePath = providers.gradleProperty("spring.gemfire.repositories").getOrElse(
      providers.environmentVariable("HOME").get() + "/.gradle/gradleRepositories.json"
    )

    val jsonString = File(repositoryConfigFilePath).readText(Charsets.UTF_8)
    val repositories = groovy.json.JsonSlurper().parseText(jsonString) as Map<*, *>
    (repositories["repositories"] as List<*>).filterNotNull().map { entry -> entry as Map<*, *> }
      .forEach { entry ->
        entry.apply {
          maven {
            url = uri(entry["url"]!! as String)
            if (!entry["username"]?.toString().isNullOrBlank()) {
              credentials {
                username = entry["username"] as String
                password = entry["password"] as String
              }
            }
          }
        }
      }
    if (providers.gradleProperty("useMavenCentral").getOrElse("false").toBoolean()) {
      gradlePluginPortal()
    }
  }
  includeBuild("build-tools/publishing")
  includeBuild("build-tools/convention-plugins")
}


rootProject.name = "spring-boot-data-gemfire"

include("spring-gemfire")
include("spring-gemfire-autoconfigure")
include("spring-gemfire-extensions")

include("spring-gemfire-starter")
include("spring-gemfire-actuator")
include("spring-gemfire-actuator-autoconfigure")
include("spring-gemfire-starter-logging")
include("spring-gemfire-starter-session")
include("spring-gemfire-starter-actuator")
include("spring-gemfire-starter-test")
include("spring-gemfire-jetty12")

include("spring-gemfire-samples")
include("spring-gemfire-samples:boot:actuator")
include("spring-gemfire-samples:boot:configuration")
include("spring-gemfire-samples:boot:security")
include("spring-gemfire-samples:caching:http-session")
include("spring-gemfire-samples:caching:inline")
include("spring-gemfire-samples:caching:inline-async")
include("spring-gemfire-samples:caching:look-aside")
include("spring-gemfire-samples:caching:multi-site")
include("spring-gemfire-samples:caching:near")
include("spring-gemfire-samples:intro:getting-started")
include("spring-gemfire-samples:intro:quick-start")
//
include("spring-geode-tests:smoke-tests:function-execution-on-region")
include("spring-geode-tests:smoke-tests:locator-application")
include("spring-geode-tests:smoke-tests:logging")
include("spring-geode-tests:smoke-tests:mock-session-caching")
include("spring-geode-tests:smoke-tests:multi-store")
include("spring-geode-tests:smoke-tests:peer-cache-application")

project(":spring-gemfire").name = "spring-gemfire"
project(":spring-gemfire-jetty12").name = "spring-gemfire-jetty12"
project(":spring-gemfire-autoconfigure").name = "spring-gemfire-autoconfigure"
project(":spring-gemfire-extensions").name = "spring-gemfire-extensions"

project(":spring-gemfire-starter").name = "spring-gemfire-starter"
project(":spring-gemfire-actuator").name = "spring-gemfire-actuator"
project(":spring-gemfire-actuator-autoconfigure").name = "spring-gemfire-actuator-autoconfigure"
project(":spring-gemfire-starter-logging").name = "spring-gemfire-starter-logging"
project(":spring-gemfire-starter-session").name = "spring-gemfire-starter-session"
project(":spring-gemfire-starter-actuator").name = "spring-gemfire-starter-actuator"
project(":spring-gemfire-starter-test").name = "spring-gemfire-starter-test"

dependencyResolutionManagement {
  repositories {
    if (providers.gradleProperty("useMavenLocal").getOrElse("false").toBoolean()) {
      mavenLocal()
    }
    val repositoryConfigFilePath = providers.gradleProperty("spring.gemfire.repositories").getOrElse(
      providers.environmentVariable("HOME").get() + "/.gradle/gradleRepositories.json"
    )

    val jsonString = File(repositoryConfigFilePath).readText(Charsets.UTF_8)
    val repositories = groovy.json.JsonSlurper().parseText(jsonString) as Map<*, *>
    (repositories["repositories"] as List<*>).filterNotNull().map { entry -> entry as Map<*, *> }
      .forEach { entry ->
        entry.apply {
          maven {
            url = uri(entry["url"]!! as String)
            if (!entry["username"]?.toString().isNullOrBlank()) {
              credentials {
                username = entry["username"] as String
                password = entry["password"] as String
              }
            }
          }
        }
      }
    if (providers.gradleProperty("useMavenCentral").getOrElse("false").toBoolean()) {
      gradlePluginPortal()
    }
  }
  versionCatalogs {
    create("libs") {
      overrideProperty("gemfireVersion")
      overrideProperty("springDataGemFireVersion")
      overrideProperty("springSessionDataGemFireVersion")
      overrideProperty("springBootVersion", "spring-boot.version")
      overrideProperty("springDataBomVersion", "spring-data-bom.version")
      overrideProperty("springFrameworkVersion", "spring-framework.version")
      overrideProperty("springSecurityVersion", "spring-security.version")
      overrideProperty("springSessionBomVersion", "spring-session.version")
    }
  }
}

// Gradle has no built-in way to override a version catalog value from the command line
// (https://github.com/gradle/gradle/issues/20070). Overriding it in settings is the
// supported approach: pass -P<name>=<version> or -D<name>=<version>, where <name> is the
// catalog version key or one of its aliases. The aliases for the Spring BOM versions are the
// property names Spring Boot uses to override its managed versions
// (https://docs.spring.io/spring-boot/appendix/dependency-versions/properties.html).
// Spring Boot publishes no such property for itself, so spring-boot.version is a name used here.
fun VersionCatalogBuilder.overrideProperty(versionKey: String, vararg aliases: String) {
  val extraProperties = (settings as? ExtensionAware)?.extensions?.extraProperties
  val value = (listOf(versionKey) + aliases).firstNotNullOfOrNull { name ->
    System.getProperty(name)
      ?: extraProperties?.let { if (it.has(name)) it.get(name) as? String else null }
  }
  if (value != null) {
    logger.debug("Overriding $versionKey: $value")
    version(versionKey, value)
  }
}
