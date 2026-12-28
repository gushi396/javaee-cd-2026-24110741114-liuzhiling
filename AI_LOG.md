# AI_LOG

## 1. 使用说明

| 项目 | 内容 |
| --- | --- |
| 作者 | 刘志翎 |
| 学号 | 24110741114 |
| 项目 | J.4A 班级学生成绩管理系统 |
| 记录日期 | 2026-12-28 |
| AI 工具 | IDE 内置 AI 编程助手（通义灵码）、对话式 AI 助手 |
| 使用原则 | AI 仅用于生成草稿、解释报错、补全配置和整理文档；所有进入仓库的代码、SQL、配置和文档均经人工检查、本地运行验证后再提交 |

## 2. 人工审查流程

1. AI 先给出代码片段、SQL 草稿或配置示例。
2. 人工核对课程技术基线：JDK 11、Tomcat 9、Java EE 8、javax.*、Struts 2 6.x。
3. 在 IDEA 和 Tomcat 9 中编译、启动、登录、访问教师端和学生端页面。
4. 核对数据库表结构、唯一约束、外键、成绩范围和权限控制。
5. 只保留运行验证通过的修改；不合适的 AI 建议不进入仓库。

## 3. 代码与设计阶段记录

| 日期 | 阶段 | AI 参与内容 | 人工检查与修改 | 验证位置 |
| --- | --- | --- | --- | --- |
| 2026-12-01 | Maven 项目初始化 | AI 生成 Struts 2 + JSP + JDBC 的 war 项目骨架和依赖草稿 | 人工核对 `pom.xml`：JDK 11、Struts 2 6.12.0、javax.servlet、MySQL 8 驱动、DBCP2、jBCrypt；排除不兼容的 Tomcat 10/Jakarta 依赖 | `pom.xml`、`src/main/resources/struts.xml` |
| 2026-12-01 | 数据库连接 | AI 草稿曾直接在代码中写数据库账号密码并手动关闭连接 | 人工改为 `DBUtil`：DBCP2 连接池读取 `dbcpconfig.properties`，支持 `SM_DB_URL/SM_DB_USER/SM_DB_PASSWORD` 环境变量覆盖；DAO 使用 try-with-resources 释放连接和结果集 | `util/DBUtil.java`、各 DAO 类 |
| 2026-12-01 | 登录与 Session | AI 草稿给出普通账号密码查询流程 | 人工核对 BCrypt 校验；登录成功后销毁旧 Session 再创建新 Session；身份选择错误时允许另一种身份重试；未登录由拦截器跳转登录页 | `action/LoginAction.java`、`interceptor/LoginInterceptor.java`、`dao/UserDao.java` |
| 2026-12-01 | 成绩录入 | AI 草稿使用普通 `double.parseDouble` 解析，未处理全角数字和格式错误 | 人工增加 `ScoreConverter` 类型转换器；增加 Struts 校验 XML；数据库保留 CHECK 约束兜底；成绩只允许 0~100、最多一位小数 | `converter/ScoreConverter.java`、`ScoreEditAction-scoreSave-validation.xml`、`sql/schema.sql` |
| 2026-12-01 | 课程归属权限 | AI 草稿主要依赖前端隐藏课程 ID，后端只按课程 ID 查询 | 人工在 DAO 层增加 `teacher_id` 条件：`findOwned(courseId, teacherId)`，更新课程和管理学生时都校验当前教师是否拥有课程；越权访问返回 403 | `dao/CourseDao.java`、`action/teacher/*` |
| 2026-12-01 | 选课关系 | AI 草稿曾按“课程默认包含全部学生”设计 | 人工补建 `course_student` 选课表；成绩列表、加入/移出、整班加入、统计均以选课表为准；已有成绩的学生禁止移出 | `dao/CourseStudentDao.java`、`sql/schema.sql`、`sql/migrate-v2.sql` |
| 2026-12-01 | 成绩统计 | AI 草稿用选课总人数作为及格率分母，未区分未录入成绩 | 人工改为：已录入人数按 `COUNT(sc.score)` 统计；平均分、最高分、最低分只聚合已有成绩；及格率分母为已录入成绩人数 | `dao/ScoreDao.java`、`entity/CourseStat.java`、`teacher/stats.jsp` |
| 2026-12-01 | 学生管理 | AI 草稿给出新学生插入和学号查重思路 | 人工核对学号正则 6~20 位数字；新学生密码使用 BCrypt 加密后的初始密码；学号重复在 Action 和数据库唯一约束两层处理；可选学生列表按班级过滤 | `dao/StudentDao.java`、`action/teacher/StudentAction.java`、`StudentAction-studentSave-validation.xml` |
| 2026-12-01 | 部署脚本 | AI 生成 Ubuntu 部署脚本草稿 | 人工核对 JDK 11、Maven 3.9.x、Tomcat 9、MySQL 8 的安装顺序；补建库、导入 SQL、war 部署和排错说明 | `deploy/install-ubuntu.sh`、`DEPLOY.md` |
| 2026-12-03 | 实验报告 | AI 按实验目的、环境、步骤、代码、截图、结论和问题记录整理八份报告 | 人工补充本地运行截图、报错排查过程、命令和个人操作痕迹；报告中与实际运行环境不一致的说法不作为交付依据 | `reports/`、`screenshots/` |
| 2026-12-28 | 交付文档 | AI 协助整理需求、架构、数据库和 AI 使用记录草稿 | 人工对照当前源码、SQL 脚本和 Struts 配置核对字段、约束、动作权限和环境变量，再写入仓库 | `需求文档.md`、`架构与数据库文档.md`、本文件 |

## 4. AI 建议但未采用的内容

| AI 建议 | 未采用原因 | 当前处理方式 |
| --- | --- | --- |
| 使用 Spring Boot 3、Spring MVC 或 MyBatis | 课程基线要求 Java EE 8、Struts 2 6.x、原生 JDBC；Spring Boot 3 默认 Jakarta 命名空间，不能部署到 Tomcat 9 | 保持 Struts 2 + Action + DAO + JSP |
| 使用 Tomcat 10、Jakarta Servlet 9+ | Tomcat 10 使用 `jakarta.*` 包，与现有 Struts 2 6.x、javax Servlet 4.0 不兼容 | 固定使用 Tomcat 9.0.x |
| 升级到 Struts 7 | Struts 7 已切换到 Jakarta 包，和课程允许的 Tomcat 9 基线冲突 | 使用 Struts 2 6.12.0 |
| 在数据库中保存明文密码便于演示 | 明文密码存在泄露风险，课程项目也要求密码安全处理 | 统一使用 jBCrypt 哈希，演示账号初始密码为 `123456` |
| 用 Docker 镜像一键部署 | 当前课程交付环境重点是本机 IDEA + Tomcat 9 + MySQL 8；未在本机验证 Docker 部署链路 | 保留 Maven war 包和 Ubuntu 脚本，不写入未经验证的 Docker 方案 |
| 只在前端隐藏教师/学生菜单做权限控制 | 前端隐藏不能阻止直接访问 URL | 后端增加登录拦截器、角色校验和课程归属校验 |

## 5. 未由 AI 直接完成的部分

- 课程选题确认、角色划分和验收口径整理。
- IDEA、Tomcat 9、MySQL 8 本地环境的实际启动和访问验证。
- 演示账号登录、成绩录入、选课管理、统计页面的人工操作和截图。
- Git 提交记录、问题排查记录和最终仓库文件核对。
- 对 AI 生成代码中的权限、SQL 注入、连接释放、版本兼容性和业务规则进行最终判断。

## 6. 已知遗留事项

1. 本机 `score_db` 当前可能只保留部分演示成绩；完整演示数据以 `sql/data.sql` 为准，重新初始化脚本后可恢复 2 名教师、12 名学生、3 门课程及对应成绩。
2. 搭档仓库的复验截图和 issue 闭环结果尚未在本仓库截图中补充。
3. 部署文档中的 Ubuntu 脚本为可交付方案；本机实际复验以 Windows 11 + Tomcat 9 + MySQL 8 为准。
4. 后续如补充密码修改、Excel 导入导出、管理员后台等功能，需要在本日志中继续记录 AI 参与范围和人工验证结果。
