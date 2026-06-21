# 校园任务管家 CampusTaskManager

## 项目说明
本项目是一个可直接用 Android Studio 打开的原生 Android 应用，使用 Java + SQLite 实现“校园学习任务管理”。

- 前端：`MainActivity` 程序化构建页面，包含添加表单、统计栏、搜索筛选和任务列表。
- 后端：`TaskRepository` + `TaskDao` 封装业务逻辑和数据库访问，相当于本地后端服务层。
- 数据持久化：`SQLiteOpenHelper` 创建并维护 `tasks` 数据表，支持增删改查。

## 重要：国内 Gradle 镜像配置
为避免国内网络访问 Gradle 官方服务器不稳定，本项目已配置国内镜像：

1. `gradle/wrapper/gradle-wrapper.properties`
   - `distributionUrl=https\://mirrors.cloud.tencent.com/gradle/gradle-8.7-bin.zip`
2. `settings.gradle`
   - Maven 仓库优先使用阿里云镜像：`maven.aliyun.com/repository/google`、`maven.aliyun.com/repository/public`、`maven.aliyun.com/repository/gradle-plugin`

## 打开方式
1. 解压项目压缩包。
2. Android Studio 选择 `File -> Open`，打开 `CampusTaskManager` 文件夹。
3. 等待 Gradle Sync 完成。
4. 选择模拟器或真机，点击运行。

若首次打开仍提示下载 Gradle 失败，检查 `gradle-wrapper.properties` 是否保持为腾讯云镜像地址，不要恢复为 `services.gradle.org`。
