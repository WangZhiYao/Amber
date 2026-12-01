package cn.floriax.amber.buildlogic

import org.gradle.api.JavaVersion

/**
 * Global build configuration: the single source of truth for app id, version and SDK levels.
 *
 * Modules no longer declare compileSdk, minSdk or versionCode themselves; the convention
 * plugins read the values from here.
 *
 * @author WangZhiYao
 * @since 2026/9/23
 */
object AppConfig {

    // --- Application identity and version ---

    const val APPLICATION_ID = "cn.floriax.amber"

    const val VERSION_CODE = 1
    const val VERSION_NAME = "1.0"

    // --- SDK levels ---

    /** Major API level to compile against: the "37" of android-37.2. */
    const val COMPILE_SDK = 37

    /**
     * Minor API level to compile against: the ".2" of android-37.2.
     *
     * Kept in sync with what the Compose BOM requires, e.g. Compose 1.13.0
     * (BOM 2026.11.01) needs compileSdk 37.1+; android-37.2 is the installed
     * platform that satisfies it.
     */
    const val COMPILE_SDK_MINOR = 2

    const val MIN_SDK = 28
    const val TARGET_SDK = 37

    // --- Compiler options ---

    /** Java / Kotlin target. AGP 9 has built-in Kotlin, so jvmTarget follows compileOptions. */
    val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_21
}
