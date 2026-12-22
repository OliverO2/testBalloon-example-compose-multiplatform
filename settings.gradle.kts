dependencyResolutionManagement {
    dependencyResolutionManagement {
        pluginManagement {
            repositories {
                projectRepositories()
            }
        }
        @Suppress("UnstableApiUsage")
        repositories {
            projectRepositories()
        }
    }
}

private fun RepositoryHandler.projectRepositories() {
    google {
        @Suppress("UnstableApiUsage")
        mavenContent {
            includeGroupAndSubgroups("androidx")
            includeGroupAndSubgroups("com.android")
            includeGroupAndSubgroups("com.google")
        }
    }
    mavenCentral()
    System.getProperty("user.home")?.let { home ->
        maven(url = uri("$home/.m2/local-repository"))
    }
    maven(url = uri("https://packages.jetbrains.team/maven/p/kt/bootstrap"))
    gradlePluginPortal()
}
