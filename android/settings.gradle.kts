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
}

plugins {
    id("dev.flutter.flutter-plugin-loader") version "1.0.0"
    // Flutter 3.50.1 要求 AGP >= 9.1.1（3.47.x 时 9.1.0 就够）
    id("com.android.application") version "9.1.1" apply false
    // flutter_live2d 是 path 依赖（plugins/flutter_live2d），它是 library 模块，
    // 必须在这里声明 com.android.library 的版本 ——
    // 否则报 "Plugin [id: 'com.android.library'] was not found"。
    // （作为 pub 依赖时，Flutter 的插件加载器会单独给它配 AGP，不需要这一行）
    id("com.android.library") version "9.1.1" apply false
    id("org.jetbrains.kotlin.android") version "2.4.0" apply false
}

include(":app")
