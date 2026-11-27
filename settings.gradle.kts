pluginManagement {
    repositories {
        // 与 yuris-kernel / Tyranor-Next 的本地构建环境一致：先走国内镜像，
        // 离线缓存也按同一仓库命中。
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        google()
        mavenCentral()
    }
}

rootProject.name = "Tyranor-Next-YU-RIS"
include(":app")
