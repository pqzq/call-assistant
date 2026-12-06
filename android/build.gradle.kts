allprojects {
    repositories {
        // 国内镜像优先，避免 google() 直连超时
        maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
        maven { url = uri("https://repo.huaweicloud.com/repository/maven/") }
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
subprojects {
    // 插件模块（pub 缓存在 C:）与本项目 build 目录（D:）不在同一磁盘根，
    // 而 AGP 在 unitTests.includeAndroidResources=true 时会创建 GenerateTestConfig 任务，
    // 它用相对路径把模块目录连到 build 目录，跨盘会抛
    // "this and base files have different roots" 并让配置阶段直接失败。
    // Flutter 应用构建不会跑插件的单元测试，这里统一关掉。
    afterEvaluate {
        plugins.withId("com.android.library") {
            // 必须显式构造 Action：Kotlin 2.4 下尾随 lambda 不再自动做 SAM 转换，
            // 直接写 extensions.configure<T>("android") { } 会报
            // "Argument type mismatch: actual type is '() -> Unit'"。
            extensions.configure(
                com.android.build.api.dsl.LibraryExtension::class.java,
                org.gradle.api.Action<com.android.build.api.dsl.LibraryExtension> {
                    testOptions.unitTests.isIncludeAndroidResources = false
                },
            )
        }
    }
}
subprojects {
    project.evaluationDependsOn(":app")
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
