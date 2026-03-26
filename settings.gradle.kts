pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://maven.google.com")
    }
}
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "match"
include(":app")
include(":core:domain")
include(":core:testing")
include(":core")
include(":core:data")
include(":core:notifications")
include(":api_client")
include(":designkit")
include(":feature")
include(":feature:onboarding")
include(":navigation")
include(":feature:auth")
include(":feature:auth:login")
include(":feature:auth:register")
include(":feature:form")
include(":feature:matching")
include(":feature:debug-panel")
include(":feature:profile")
include(":feature:chats")
include(":feature:chats:chatlist")
include(":feature:chats:chat")
include(":feature:meetup-verify")
