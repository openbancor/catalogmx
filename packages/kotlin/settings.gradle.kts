pluginManagement {
    repositories {
        gradlePluginPortal()
        // Fallback: every plugin marker used by build.gradle.kts is also on Maven
        // Central, so a transient Plugin Portal outage does not fail the build.
        mavenCentral()
    }
}

rootProject.name = "catalogmx"
