buildscript {
    dependencies {
        // AGP 9 trae Kotlin integrado; esto fija la versión del compilador.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
}
