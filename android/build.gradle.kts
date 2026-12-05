// Top-level build file where you can add common configuration options
// shared by all sub-projects/modules.
buildscript {
    dependencies {
        // AGP 9 内置 Kotlin；显式使用与 Compose/KSP 插件一致的 KGP 版本
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21")
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:2.3.15")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}