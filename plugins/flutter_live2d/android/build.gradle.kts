group = "com.linh18nd.flutter_live2d"
version = "1.0.2"

// ⚠️ 不要在这里写 buildscript { classpath(AGP) }：
// 这个插件是 path 依赖（plugins/flutter_live2d），插件版本由根项目的
// android/settings.gradle.kts 统一提供（AGP 9.1.1 / Kotlin 2.4.0）。

allprojects {
    repositories {
        // 与根项目一致：国内镜像优先
        maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
        maven { url = uri("https://repo.huaweicloud.com/repository/maven/") }
        google()
        mavenCentral()
    }
}

plugins {
    id("com.android.library")
    id("kotlin-android")
}

// AGP 9 的新 DSL（android.newDsl=true）：
// 老写法里的 kotlinOptions / sourceSets.java.srcDirs 已被标成 error，这里按新方式写。
android {
    namespace = "com.linh18nd.flutter_live2d"
    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        minSdk = 24
        ndkVersion = "27.2.12479018"

        externalNativeBuild {
            cmake {
                cppFlags("-std=c++14")
                arguments(
                    "-DANDROID_STL=c++_shared",
                    "-DANDROID_ARM_NEON=TRUE"
                )
                abiFilters("arm64-v8a", "x86_64")
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("CMakeLists.txt")
            version = "3.10.2"
        }
    }

    packaging {
        jniLibs {
            keepDebugSymbols += setOf("**/*.so")
        }
    }

    // 不再写 sourceSets { java.srcDirs("src/main/kotlin") }：
    // Kotlin 插件默认就认 src/main/kotlin，新 DSL 里 srcDirs 已被 directories 取代
}

// AGP 9 移除了 android { kotlinOptions }，改在顶层 kotlin 扩展里设
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation("org.mockito:mockito-core:5.0.0")
}
