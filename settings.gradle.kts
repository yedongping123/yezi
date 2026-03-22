pluginManagement {
    repositories {
        maven {
            url = uri("http://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
            // 允许使用 HTTP 协议 (默认 Gradle 7+ 强制 HTTPS)
            isAllowInsecureProtocol = true
        }
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 解析 :library 执行 publishToMavenLocal 后的坐标依赖
        mavenLocal()
        val gprKeyForResolve = providers.gradleProperty("gpr.key")
            .orElse(providers.environmentVariable("GITHUB_TOKEN"))
            .orElse("")
        if (gprKeyForResolve.get().isNotBlank()) {
            val gprUserForResolve = providers.gradleProperty("gpr.user")
                .orElse(providers.environmentVariable("GITHUB_ACTOR"))
                .orElse("")
            val ghOwner = providers.gradleProperty("GITHUB_PACKAGES_OWNER").orElse("yedongping123")
            val ghRepo = providers.gradleProperty("GITHUB_PACKAGES_REPO").orElse("yezi")
            maven {
                name = "GitHubPackagesYezi"
                url = uri("https://maven.pkg.github.com/${ghOwner.get()}/${ghRepo.get()}")
                credentials {
                    username = gprUserForResolve.get().ifBlank { ghOwner.get() }
                    password = gprKeyForResolve.get()
                }
            }
        }
        maven {
            url = uri("http://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
            // 允许使用 HTTP 协议 (默认 Gradle 7+ 强制 HTTPS)
            isAllowInsecureProtocol = true
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "My Application"
include(":app")
include(":library")
 