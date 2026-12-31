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

    /**
     * User-facing version in `major.minor.patch` form.
     *
     * [VERSION_CODE] is derived from this value, so this is the only version
     * field to edit when cutting a release (e.g. 1.0.0 -> 1.2.3, 2.0.0).
     */
    const val VERSION_NAME = "1.0.0"

    /**
     * Numeric version code derived from [VERSION_NAME]:
     * `major * 10_000 + minor * 100 + patch`.
     *
     * 1.0.0 -> 10000, 1.2.3 -> 10203, 2.0.0 -> 20000.
     * Minor and patch each get a two-digit slot, so they must stay within
     * 0..99; bump the major version instead of overflowing them.
     */
    val VERSION_CODE: Int = run {
        val parts = VERSION_NAME.split(".")
        require(parts.size == 3 && parts.all { it.toIntOrNull() != null }) {
            "VERSION_NAME must be in major.minor.patch form, was: $VERSION_NAME"
        }
        val (major, minor, patch) = parts.map(String::toInt)
        require(major >= 1 && minor in 0..99 && patch in 0..99) {
            "VERSION_NAME components out of range for the versionCode scheme " +
                    "(major >= 1, minor and patch 0..99), was: $VERSION_NAME"
        }
        major * 10_000 + minor * 100 + patch
    }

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
