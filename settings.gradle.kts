pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "MessagesM3E"
include(
    ":app",
    ":core:model",
    ":core:designsystem",
    ":core:motion",
    ":core:data",
    ":feature:inbox",
    ":feature:thread",
    ":feature:media",
    ":feature:settings"
)
