//pluginManagement {
//    repositories {
//        google()
//        mavenCentral()
//        gradlePluginPortal()
//
//    }
//
//        dependencyResolutionManagement {
//            repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
//            repositories {
//                google()
//                mavenCentral()
//
//            }
//        }
//
//        rootProject.name = "TheNewsApp"
//        include(":app")
//    }
// settings.gradle

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
} // <-- This block closes here

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
} // <-- This block is now separate

rootProject.name = "TheNewsApp"
include(":app")

