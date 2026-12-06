pluginManagement {
    val flutterSdkPath =
        run {
            val properties = java.util.Properties()
            file("local.properties").inputStream().use { properties.load(it) }
            val flutterSdkPath = properties.getProperty("flutter.sdk")
            require(flutterSdkPath != null) { "flutter.sdk not set in local.properties" }
            flutterSdkPath
        }

    includeBuild("$flutterSdkPath/packages/flutter_tools/gradle")

    repositories {
        // 国内镜像优先：直连 google() / gradlePluginPortal() 在部分网络下会超时
        maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
        maven { url = uri("https://repo.huaweicloud.com/repository/maven/") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }

    // ⚠️ 插件版本必须声明在 **pluginManagement 里**，子项目（:app 和 path 依赖的
    // plugins/flutter_live2d）才能用不带版本的 `plugins { id("...") }` 继承到。
    // 写在顶层 plugins { } 里只对 settings 自身有效，子项目会报
    // "Plugin [id: 'com.android.library'] was not found ...
    //  plugin dependency must include a version number for this source"。
    //
    // Flutter 3.50.1 要求 AGP >= 9.1.1。
    plugins {
        id("com.android.application") version "9.1.1"
        id("com.android.library") version "9.1.1"
        id("org.jetbrains.kotlin.android") version "2.4.0"
    }
}

plugins {
    id("dev.flutter.flutter-plugin-loader") version "1.0.0"

    // 两处都声明、缺一不可：
    //   pluginManagement.plugins  -> 子项目用无版本 plugins{ id(...) } 靠它继承
    //   这里的 apply false        -> 把 AGP / KGP 放进**根 build 脚本的 classpath**，
    //                              否则 android/build.gradle.kts 引用
    //                              com.android.build.api.dsl.* 会报
    //                              "Unresolved reference: android"
    // 注意：同一个 plugins{} 块里，只要有一个带 version，其余也必须带
    // （Gradle 的硬性规则），所以这里版本要重复写一遍，保持与上面一致。
    id("com.android.application") version "9.1.1" apply false
    id("com.android.library") version "9.1.1" apply false
    id("org.jetbrains.kotlin.android") version "2.4.0" apply false
}

include(":app")
