import org.gradle.accessors.dm.LibrariesForLibs

plugins {
    id("java")
    
    id("org.checkerframework")
    id("net.ltgt.errorprone")
    id("com.github.spotbugs")
}

val libs = the<LibrariesForLibs>()

checkerFramework {
    version = libs.checkerframework.checker.get().version
    checkers = listOf(
        "org.checkerframework.checker.nullness.NullnessChecker"
    )
}

dependencies {
    compileOnly(libs.spotbugs.annotations)
    testCompileOnly(libs.spotbugs.annotations)

    errorprone(libs.errorprone.core)
}

spotbugs {
  excludeFilter = rootProject.file("config/spotbugs-exclude-filter.xml")
}