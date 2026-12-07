// ⚠️ 这个文件是**保险**，删掉会导致构建失败。
//
// Flutter 加载 path 依赖的插件有两种可能的路径：
//   1) 作为子项目：rootProject.findProject(":flutter_live2d")
//      -> 用根项目 android/settings.gradle.kts 的 pluginManagement，本文件不生效
//   2) 作为独立 build：includeBuild(...)
//      -> 用本文件的 pluginManagement
//
// 如果两种情况都靠根项目，第 2 种就会退化成 Gradle 默认配置（只有
// gradlePluginPortal），而 AGP 在 google() 仓库，于是报：
//   Plugin [id: 'com.android.library'] was not found
//   - Plugin Repositories (plugin dependency must include a version number for this source)
//
// 留着它对第 1 种无害（不会被读取），对第 2 种是必需的。
pluginManagement {
    repositories {
        // 与根项目一致：国内镜像优先
        maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
        maven { url = uri("https://repo.huaweicloud.com/repository/maven/") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }

    // 版本与根项目 android/settings.gradle.kts 保持一致，升级时两处一起改
    plugins {
        id("com.android.library") version "9.1.1"
        id("org.jetbrains.kotlin.android") version "2.4.0"
    }
}

rootProject.name = "flutter_live2d"
