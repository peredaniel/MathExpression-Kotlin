pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
    // The library's catalog, so that both builds use the same versions and Dependabot updates them together.
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "MathExpression-Sample"

// The library is built from source, so the sample always shows the code in this repository.
includeBuild("..") {
    dependencySubstitution {
        substitute(module("io.github.peredaniel:mathexpression")).using(project(":mathexpression"))
    }
}

include(":app")
