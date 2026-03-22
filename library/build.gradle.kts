plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

val libraryGroupId: String = project.findProperty("LIBRARY_GROUP_ID") as String? ?: "com.myupport"
val libraryArtifactId: String = project.findProperty("LIBRARY_ARTIFACT_ID") as String? ?: "my-library"
val libraryVersion: String = project.findProperty("LIBRARY_VERSION") as String? ?: "1.0.0"
val libraryProjectUrl: String =
    project.findProperty("LIBRARY_PROJECT_URL") as String? ?: "https://github.com/yedongping123/yezi"
val githubPackagesOwner: String =
    project.findProperty("GITHUB_PACKAGES_OWNER") as String? ?: "yedongping123"
val githubPackagesRepo: String =
    project.findProperty("GITHUB_PACKAGES_REPO") as String? ?: "yezi"
val githubPackagesUrl: String = "https://maven.pkg.github.com/$githubPackagesOwner/$githubPackagesRepo"

fun githubCredentialUser(): String =
    (project.findProperty("gpr.user") as String?).takeUnless { it.isNullOrBlank() }
        ?: System.getenv("GITHUB_ACTOR").orEmpty()

fun githubCredentialToken(): String =
    (project.findProperty("gpr.key") as String?).takeUnless { it.isNullOrBlank() }
        ?: System.getenv("GITHUB_TOKEN").orEmpty()

android {
    namespace = "com.myupport.mylibrary"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 34
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation(libs.appcompat)
}

afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                groupId = libraryGroupId
                artifactId = libraryArtifactId
                version = libraryVersion
                from(components["release"])
                pom {
                    name.set(libraryArtifactId)
                    description.set("Android library for yezi (published to GitHub Packages)")
                    url.set(libraryProjectUrl)
                    scm {
                        url.set(libraryProjectUrl)
                        connection.set("scm:git:https://github.com/$githubPackagesOwner/$githubPackagesRepo.git")
                        developerConnection.set("scm:git:ssh://git@github.com/$githubPackagesOwner/$githubPackagesRepo.git")
                    }
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                }
            }
        }
        repositories {
            mavenLocal()
            val gprToken = githubCredentialToken()
            if (gprToken.isNotBlank()) {
                maven {
                    name = "githubPackages"
                    url = uri(githubPackagesUrl)
                    credentials {
                        username = githubCredentialUser().ifBlank { githubPackagesOwner }
                        password = gprToken
                    }
                }
            }
            val remoteUrl = project.findProperty("MAVEN_RELEASE_REPO_URL") as String?
            if (!remoteUrl.isNullOrBlank()) {
                maven {
                    name = "remoteRelease"
                    url = uri(remoteUrl)
                    val username = project.findProperty("MAVEN_RELEASE_REPO_USERNAME") as String?
                    val password = project.findProperty("MAVEN_RELEASE_REPO_PASSWORD") as String?
                    if (!username.isNullOrBlank() && password != null) {
                        credentials {
                            this.username = username
                            this.password = password
                        }
                    }
                }
            }
        }
    }
}
