import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.dokka)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.kover)
}

kotlin {
    // Checks the public API against the snapshot in api/: run `./gradlew updateKotlinAbi` after changing it on purpose.
    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()
    // Compiled for the Kotlin 2.3 language and API, against the 2.3 standard library, so that apps built with
    // Kotlin 2.2 or later can use it: a compiler reads metadata up to one version ahead of its own.
    coreLibrariesVersion = "2.3.0"
    // Every public declaration needs an explicit visibility and type, so nothing becomes API by accident.
    explicitApi()
    compilerOptions {
        // Java 8 bytecode, compiled against the Java 8 API, so the library runs on any Android version and JVM.
        jvmTarget = JvmTarget.JVM_1_8
        freeCompilerArgs.add("-Xjdk-release=1.8")
        languageVersion = KotlinVersion.KOTLIN_2_3
        apiVersion = KotlinVersion.KOTLIN_2_3
        allWarningsAsErrors = true
    }
}

java {
    // Matches the Kotlin target, for the Gradle module metadata consumers resolve against.
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

// The tests run on JUnit 6, which needs Java 17. Only the library is held to Java 8.
tasks.compileTestKotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.set(listOf("-Xjdk-release=17"))
    }
}
tasks.compileTestJava {
    sourceCompatibility = "17"
    targetCompatibility = "17"
}
listOf("testCompileClasspath", "testRuntimeClasspath").forEach { name ->
    configurations.named(name) {
        attributes { attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 17) }
    }
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

mavenPublishing {
    publishToMavenCentral()
    // Releases must be signed and fail without a key. Snapshots are signed only if a key is configured, so
    // `publishToMavenLocal` works without one.
    signAllPublications()
    coordinates(artifactId = "mathexpression")

    pom {
        name = "MathExpression"
        description = "Parse and evaluate arithmetic expressions from strings, with precise validation errors " +
            "and custom operand transformations."
        inceptionYear = "2026"
        url = "https://github.com/peredaniel/MathExpression-Kotlin"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "peredaniel"
                name = "Pere Daniel Prieto"
                url = "https://github.com/peredaniel"
            }
        }
        scm {
            url = "https://github.com/peredaniel/MathExpression-Kotlin"
            connection = "scm:git:https://github.com/peredaniel/MathExpression-Kotlin.git"
            developerConnection = "scm:git:ssh://git@github.com/peredaniel/MathExpression-Kotlin.git"
        }
    }
}

ktlint {
    version = libs.versions.pinterest.ktlint
}

kover {
    reports {
        // `check` fails if line coverage drops below this. The tests cover every line today; the margin leaves room
        // for defensive code that tests can't reach.
        verify {
            rule {
                minBound(95)
            }
        }
    }
}
