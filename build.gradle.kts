plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.detekt) apply false
}

spotless {
    kotlin {
        target("app/src/**/*.kt")
        targetExclude("**/build/**/*.kt")
        ktlint().setEditorConfigPath("$rootDir/.editorconfig")
        trimTrailingWhitespace()
        endWithNewline()
    }
    kotlinGradle {
        target("*.gradle.kts", "app/*.gradle.kts")
        ktlint().setEditorConfigPath("$rootDir/.editorconfig")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks.register("formatCode") {
    group = "formatting"
    description = "Auto-formats all Kotlin and Gradle Kotlin DSL files using Spotless (ktlint)."
    dependsOn("spotlessApply")
}

tasks.register("syncProject") {
    group = "help"
    description = "Resolves dependencies, validates AAR metadata, and generates BuildConfig & R (CLI Gradle Sync)."
    dependsOn(
        ":app:checkDebugAarMetadata",
        ":app:generateDebugBuildConfig",
        ":app:generateDebugRFile"
    )
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs formatting checks, Detekt static analysis, Android Lint, and unit tests."
    dependsOn("spotlessCheck", ":app:detekt", ":app:lintDebug", ":app:testDebugUnitTest")
}
