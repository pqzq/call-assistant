// flutter_live2d 作为 path 依赖时，可能被 Flutter 当作**独立 build** 加载。
// 那样它就不会用根项目的 pluginManagement，而是用这个文件 ——
// 默认只有 gradlePluginPortal()，而 AGP 在 google() 仓库里，
// 于是报：Plugin [id: 'com.android.library'] was not found。
//
// 如果它其实是作为子项目参与同一个 build，这个文件不会被读取，留着也无害。
pluginManagement {
    repositories {
        // 与根项目 android/settings.gradle.kts 一致：国内镜像优先
        maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
        maven { url = uri("https://repo.huaweicloud.com/repository/maven/") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// 插件版本与根项目保持一致（升级 AGP / Kotlin 时两处一起改）
plugins {
    id("com.android.library") version "9.1.1" apply false
    id("org.jetbrains.kotlin.android") version "2.4.0" apply false
}

rootProject.name = "flutter_live2d"
