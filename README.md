# 全球自然美景展示站

> Java EE 及高级开发课程设计 —— 一个展示与分享全球自然美景图片的轻量平台

## 一、题目信息

| 项目      | 内容                                                                      |
| ------- | ----------------------------------------------------------------------- |
| 题目名称    | 全球自然美景展示站（全球自然美景内容展示站）                                                  |
| 姓名 / 学号 | 肖本翔 / 24110741025                                                       |
| 仓库地址    | https://github.com/nearllmmensl/javaee-cd-2026-24110741025-xiaobenxiang |

## 二、项目简介

系统面向自然美景爱好者，提供全球山川、海洋、森林、湖泊、沙漠、瀑布等景观图片的浏览、检索与分类筛选；注册用户可以上传图片、点赞、收藏、发表评论、创建相册并关注其他用户。页面采用 Thymeleaf 服务端渲染，数据存储在本地 SQLite 数据库，无需安装独立数据库服务即可运行。

## 三、技术栈

| 层    | 技术选型                                                              |
| ---- | ----------------------------------------------------------------- |
| 后端框架 | Spring Boot 3.2.5（Spring MVC、Spring Validation），Java 21           |
| 视图层  | Thymeleaf + 静态资源                                                  |
| 持久层  | Spring Data JPA（Hibernate ORM）                                    |
| 数据库  | SQLite（sqlite-jdbc 3.45.2.0 + hibernate-community-dialects 6.4.4） |
| 图片处理 | Thumbnailator 0.4.20（上传原图并生成缩略图）                                  |
| 认证方式 | HttpSession 登录态 + LoginInterceptor 拦截校验                           |
| 构建工具 | Maven                                                             |
| 工具   | Lombok                                                            |

## 四、目录结构

```
javaee-cd-2026-24110741025-xiaobenxiang/
├── README.md                 # 本文件
├── AI_LOG.md                 # AI 协作记录
├── .gitignore
├── docs/
│   ├── 需求/                 # 需求规格说明书（角色、功能、流程、验收标准）
│   ├── 设计/                 # 架构说明书、数据库说明书、接口清单
│   └── 测试/                 # 测试用例集、测试报告、缺陷登记与回归记录
├── db/
│   ├── schema.sql            # SQLite 建表 DDL（离线复现/审阅用）
│   └── data.sql              # 分类、标签初始化数据
└── src/main/
    ├── java/com/scenery/     # config / controller / entity / interceptor / repository / service / util
    └── resources/            # application.yml、data.sql、templates 页面
```

## 五、本地运行步骤

1. 环境准备：JDK 21、Maven 3.8+（SQLite 为嵌入式数据库，无需额外安装数据库服务）。
2. （可选）初始化数据库：应用启动时由 JPA `ddl-auto=update` 自动建表；`db/data.sql` 中的分类、标签数据由 `src/main/resources/data.sql` 加载。
3. 配置数据源与上传路径：`src/main/resources/application.yml` 中的数据库路径、上传目录按本机实际位置调整；本机专属配置建议放到 `application-local.yml`（已被 .gitignore 忽略），不要提交真实本地绝对路径。
4. 构建并启动：在项目根目录执行 `mvn spring-boot:run`。
5. 访问：浏览器打开 http://localhost:8080 ；注册账号后可使用上传、点赞、收藏、评论、相册、关注等功能。

## 六、数据库初始化说明

- 持久化方式：Spring Data JPA 实体映射，启动时自动建表（`ddl-auto=update`）。
- 初始化脚本：分类（nature / human / region 三类）与标签数据见 `db/data.sql`，应用加载同源文件 `src/main/resources/data.sql`。
- 表结构字段与约束详见 `docs/设计/数据库设计说明书.md`。

## 七、当前实现范围与待改进项

**已实现**：首页最新/热门、公开图片浏览与分页、按自然类型/人为类型/地区分类筛选、关键词搜索、图片详情与浏览量统计、注册登录登出、上传图片（含缩略图）、点赞、收藏、评论、创建相册并加入图片、关注/粉丝、个人主页与我的收藏。

**待改进（已登记在 docs/测试/缺陷登记与回归记录.md）**：

1. 密码当前为 SHA-256（无盐）哈希，安全性不足，后续建议改为 BCrypt 加盐存储。
2. 当前未实现管理员后台，系统角色为游客与注册用户；后台内容管理为后续扩展项。
3. 历史提交中曾包含编译产物 `target/`、本地库 `scenery.db` 与测试上传图片，已在 `.gitignore` 中排除，需从仓库中移除已跟踪的上述文件。
4. `application.yml` 中存在本地绝对路径，需改为相对路径或本地覆盖配置。

## 八、AI 工具使用声明

- 本项目在需求梳理、文档撰写、代码补全、报错排查、测试骨架等环节使用了 AI 编程工具，逐条协作情况见 `AI_LOG.md`。
- 所有 AI 生成内容均经本人阅读、理解与修改，核心业务规则、分层设计与代码实现可在答辩中逐条解释。
- 未使用 AI 整包生成项目，未伪造运行结果、测试数据与提交记录。
