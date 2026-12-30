# J.4A 班级学生成绩管理系统

Java EE 课程设计（课题 J.4A：班级学生成绩管理 —— 教师录入 / 学生查询 / 平均分 / 及格率）

| 项目 | 内容 |
| --- | --- |
| 仓库名 | `javaee-cd-2026-24110741114-liuzhiling` |
| 学生 | 刘志翎 |
| 学号 | 24110741114 |
| 专业 | 软件工程 |
| AI 工具 | IDE 内置 AI 编程助手（通义灵码）、对话式 AI 助手；使用记录见 [AI_LOG.md](AI_LOG.md) |

## 一、功能

| 角色 | 功能 |
| --- | --- |
| 教师 | 登录；查看自己任教的课程；**添加课程 / 编辑课程**（课程名、学分）；**课程学生管理**（勾选 / 按学号 / 整班把学生加入课程，移出学生，修改学生信息）；**录入学生**（新学生可同时加入一门课程）；查看课程学生成绩列表；**录入 / 修改**单个学生成绩；**成绩统计**（每门课程的选课人数、平均分、最高分、最低分、及格人数、及格率） |
| 学生 | 登录（学号）；**查询本人所选课程的成绩**（成绩、是否及格），以及已出成绩门数、平均分、不及格门数 |

业务规则：

- 成绩必须是 0 ~ 100 的数字，最多一位小数（Struts 校验 XML + 自定义类型转换器，数据库还有 CHECK 约束兜底）
- 同一学生同一门课程只有一条成绩（数据库唯一约束 `uk_student_course`，保存时 `INSERT ... ON DUPLICATE KEY UPDATE`）
- 课程的学生由选课表 `course_student` 决定（唯一约束 `uk_course_student`）；成绩列表、录入、统计都只针对选了这门课的学生
- 课程名必填、不超过 50 字，学分 0.5 ~ 10；学号 6 ~ 20 位数字且不能重复；新学生初始密码 `123456`（BCrypt 加密）
- 学生在某门课已有成绩时不能移出该课程（提示“已有成绩，不能移出”）
- 教师只能管理**自己任教课程**的成绩和学生（加入 / 移出 / 修改信息），越权访问返回 403
- 学生只能看到自己的成绩（学生 id 取自 session，不从参数读取）
- 及格率 = 成绩 ≥ 60 的人数 ÷ 已录入成绩人数
- 未登录访问任何页面都会跳转到登录页；密码使用 BCrypt 加密存储

## 必备交付文档

| 文档 | 说明 |
| --- | --- |
| [需求文档](需求文档.md) | 角色、功能需求、业务规则、非功能需求和验收标准 |
| [架构与数据库文档](架构与数据库文档.md) | 分层架构、请求链路、模块职责、表结构和安全设计 |
| [接口清单](docs/接口清单.md) | Struts Action、请求参数、权限、结果与错误场景 |
| [测试用例与报告](docs/测试用例与报告.md) | 手工测试用例、缺陷登记、回归记录和后续风险 |
| [评审整改记录](docs/评审整改记录.md) | 第 1、2 版评语逐条对应的修改位置与验证方式 |
| [AI_LOG](AI_LOG.md) | AI 使用范围、人工审查流程、采用与未采用的建议 |
| [部署验证记录](docs/部署验证记录.md) | 本机 Windows + Tomcat 9 + MySQL 8 的部署步骤与实测结果 |
| [工程总结报告](docs/工程总结报告.md) | 规模、架构决策、难点、质量保障、评审闭环与不足 |
| [答辩材料](docs/答辩/) | 答辩 PPT、演示脚本、AI 使用说明 |

## 二、技术栈（严格按课程要求）

| 项 | 版本 |
| --- | --- |
| Java EE | Java EE 8，**javax** 命名空间（不使用 jakarta、不使用 Spring） |
| Web 容器 | Tomcat **9.0.x** |
| JDK | **11**（`maven.compiler.release=11`） |
| MVC 框架 | **Struts 2 6.x**（6.12.0，javax 版本线；Struts 7 是 jakarta 不能用） |
| 视图 | JSP 2.3 + JSTL 1.2 + Struts 标签 |
| 数据访问 | 原生 JDBC + **DBCP2 连接池**（`dbcpconfig.properties`） |
| 数据库 | MySQL 8 |
| 构建 | Maven 3.8+（war 包） |
| 其它 | jBCrypt（密码加密）、session 登录 |

用到的 Struts 2 知识点：

| 知识点 | 位置 |
| --- | --- |
| 自定义拦截器（登录 + 角色检查） | `interceptor/LoginInterceptor.java`，`struts.xml` 中的 `teacherStack` / `studentStack` |
| ModelDriven | `action/teacher/ScoreEditAction.java`（模型 `ScoreForm`） |
| 校验 XML | `LoginAction-doLogin-validation.xml`、`ScoreEditAction-scoreSave-validation.xml`、`CourseEditAction-courseSave-validation.xml`、`StudentAction-studentSave/studentUpdate-validation.xml` |
| 类型转换 | `converter/ScoreConverter.java` + `ScoreForm-conversion.properties`（支持全角数字，非数字给出转换错误） |
| 国际化提示文字 | `messages.properties` |
| 全局结果 / 全局异常映射 | `struts.xml` 的 `base` 包 |
| store 拦截器（重定向后显示提示信息） | `struts.xml` 的 `teacherStack` |

## 三、目录结构

```
javaee-cd-2026-24110741114-liuzhiling
├── pom.xml
├── README.md
├── DEPLOY.md
├── 需求文档.md
├── 架构与数据库文档.md
├── AI_LOG.md
├── docs/
│   ├── 接口清单.md
│   ├── 测试用例与报告.md
│   ├── 评审整改记录.md
│   ├── 部署验证记录.md
│   ├── 工程总结报告.md
│   └── 答辩/
│       ├── 答辩PPT.pptx
│       ├── 演示脚本.md
│       └── AI使用说明.md
├── sql/
│   ├── schema.sql          建库建表（score_db）
│   ├── data.sql            演示数据（2 名教师、12 名学生、3 门课程）
│   └── migrate-v2.sql      旧库升级：补建选课表 course_student
├── src/main/java/com/kmu/score/
│   ├── action/             LoginAction、LogoutAction、BaseAction
│   │   ├── teacher/        CourseListAction、CourseEditAction、CourseStudentsAction、EnrollAction、
│   │   │                   StudentAction、ScoreListAction、ScoreEditAction、StatsAction
│   │   └── student/        MyScoreAction
│   ├── converter/          ScoreConverter（Struts 类型转换器）
│   ├── dao/                UserDao、CourseDao、ScoreDao、StudentDao、CourseStudentDao（JDBC）
│   ├── entity/             LoginUser、Course、Student、ScoreRow、ScoreForm、CourseStat
│   ├── interceptor/        LoginInterceptor
│   ├── service/            ScoreStatService（成绩统计）、StudentScoreSummary
│   └── util/               DBUtil（DBCP2 + 事务）、AppListener
├── src/main/resources/
│   ├── struts.xml
│   ├── messages.properties
│   ├── dbcpconfig.properties.example
│   └── com/kmu/score/...   校验 XML、类型转换配置
├── src/test/java/com/kmu/score/
│   ├── service/ScoreStatServiceTest.java     统计口径 8 例
│   ├── converter/ScoreConverterTest.java     成绩转换 8 例
│   └── util/PasswordHashTest.java            BCrypt 5 例
├── src/main/webapp/
│   ├── WEB-INF/web.xml
│   ├── WEB-INF/jsp/        login、teacher/*、student/*、error/*、common/*
│   └── static/css/style.css
├── deploy/install-ubuntu.sh  Ubuntu 22.04 一键部署
├── screenshots/
├── reports/                 JavaEE 实验一至八报告
├── README.md
└── DEPLOY.md
```

## 四、数据库配置

`src/main/resources/dbcpconfig.properties` 是本机未纳入 Git 的本地配置，仓库中只保留 `dbcpconfig.properties.example` 模板。运行时优先读取环境变量 `SM_DB_URL`、`SM_DB_USER`、`SM_DB_PASSWORD`；未配置环境变量时，可按模板复制成本地 `dbcpconfig.properties` 填写本机数据库信息，该文件不会提交到仓库。

| 环境变量 | 示例 |
| --- | --- |
| `SM_DB_URL` | `jdbc:mysql://localhost:3306/score_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8` |
| `SM_DB_USER` | `sm` 或本机数据库用户名 |
| `SM_DB_PASSWORD` | 本机数据库密码，不写入仓库 |

本地不想设置环境变量时，可以参考 `dbcpconfig.properties.example` 在本地填上密码（不要提交）。

## 五、在 IDEA + Tomcat 9 中运行

1. 准备环境：JDK 11、Maven 3.8+、Tomcat 9.0.x、MySQL 8。
2. 建库并导入演示数据（MySQL 命令行或 Navicat 执行均可）：
   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < sql/schema.sql
   mysql -uroot -p --default-character-set=utf8mb4 < sql/data.sql
   ```
   创建数据库用户（也可以直接用 root，把环境变量改成 root 的账号密码）：
   ```sql
   CREATE USER 'sm'@'localhost' IDENTIFIED BY '123456';
   GRANT ALL PRIVILEGES ON score_db.* TO 'sm'@'localhost';
   ```
   > 注意：`schema.sql` 会先 `DROP DATABASE score_db`，重新执行会清空已有成绩。
   > 已经用旧版本建过库、想保留数据时，只执行 `sql/migrate-v2.sql`（补建选课表，并把现有学生加入现有课程）。
3. IDEA：`File → Open` 选择项目根目录（按 Maven 项目导入），`Project Structure` 中 SDK 选 JDK 11。
4. `Run → Edit Configurations → + → Tomcat Server → Local`，Application server 选 Tomcat 9；
   `Deployment` 页添加 artifact `class-score-system:war exploded`，Application context 填 **`/score-sys`**；
   `Startup/Connection` 页勾选 Pass environment variables，添加 `SM_DB_USER=sm`、`SM_DB_PASSWORD=123456`（`SM_DB_URL` 用默认即可）。
5. 启动后访问 <http://localhost:8080/score-sys/>。

命令行打包：`mvn clean package`，得到 `target/score-sys.war`，复制到 Tomcat 9 的 `webapps/` 即可。

## 六、演示账号（密码都是 123456）

| 角色 | 账号 | 姓名 | 说明 |
| --- | --- | --- | --- |
| 教师 | `wangjg` | 王建国 | 任教《Java EE 程序设计》《数据库原理》（数据库原理有 2 人未录入，可演示录入） |
| 教师 | `lihm` | 李慧敏 | 任教《数据结构》 |
| 学生 | `2024110101` ~ `2024110112` | 张伟、王芳、李娜、刘洋 …… | 软件工程2401班，共 12 人，都已选 3 门课程 |

登录页先选择“教师”或“学生”身份，学生用学号登录。

演示新功能（用 `wangjg` 登录）：

1. 我的课程 → **添加课程**（如“软件测试”，学分 2.5），列表里可“编辑课程”；
2. 顶部 **录入学生**：填学号、姓名、班级，可选“同时加入课程”，保存后提示初始密码 123456；
3. 课程的 **学生管理**：勾选学生 / 输入学号点“加入课程”，或选择班级“整班加入”；“修改信息”可改学号、姓名、班级；
   “移出”没有成绩的学生会成功，移出已有成绩的学生会被拒绝；
4. 用新学生学号 + 123456 登录，只能看到自己已选的课程。

## 七、运行截图

| 页面 | 截图 |
| --- | --- |
| 登录 | ![登录](screenshots/01-login.png) |
| 教师录入成绩（输入 105 时的校验提示） | ![录入](screenshots/02-teacher-entry-validation.png) |
| 教师课程成绩列表（保存后提示） | ![成绩列表](screenshots/03-teacher-score-list.png) |
| 成绩统计（平均分 / 最高 / 最低 / 及格率） | ![统计](screenshots/04-teacher-stats.png) |
| 学生查询成绩 | ![学生](screenshots/05-student-scores.png) |
| 我的课程（添加课程后） | ![课程](screenshots/06-teacher-courses.png) |
| 课程学生管理（加入 / 移出 / 修改信息 / 整班加入） | ![学生管理](screenshots/07-course-students.png) |
| 录入学生（学号重复时的提示） | ![录入学生](screenshots/08-teacher-student-add.png) |

## 八、部署到 Ubuntu 22.04 虚拟机

见 [DEPLOY.md](DEPLOY.md)，一条命令：`sudo bash deploy/install-ubuntu.sh`。
DEPLOY.md 同时给出数据备份与恢复命令（每日 `mysqldump` + 保留 7 天），对应需求文档 NF-B1~NF-B4。

## 九、本轮评语整改对照

第 1 版、第 2 版评语逐条对应处理位置，详见 [docs/评审整改记录.md](docs/评审整改记录.md)。摘要：

| 评语要点 | 处理位置 | 处理方式 |
| --- | --- | --- |
| 需求文档 T-02 描述不完整 | 需求文档 §4.2 T-02 | 补全校验规则（名称 1~50 字、学分 0.5~10）与保存成功后重定向 `/teacher/courses.action` 并提示“保存成功”的跳转逻辑 |
| 缺少非功能需求 | 需求文档 §6.1~§6.4 | 拆成性能与容量（响应 ≤2s、50 并发、批量 ≤1s）、安全、可用性/兼容性/可维护性、备份与恢复四张量化表，并补验收标准 11~14 |
| ADR 表格未完成 | 架构与数据库文档 §2.2 | 扩为 ADR-01~ADR-11，每条给出选定方案、备选方案、四维对比说明与放弃原因（含 Struts2 vs Spring MVC、原生 JDBC vs ORM） |
| `uk_student_course` 未说明 | 架构与数据库文档 §7.6.1、§7.7 | 新增唯一约束的三条业务意义（一条成绩 / 幂等保存 / 移出判断），并加全库约束汇总表逐条说明业务意义 |
| 缺学生端成绩查询接口 | docs/接口清单.md §4.1 | 补 `/student/scores.action` 的权限、参数、处理流程、返回对象字段与口径说明（学生 id 取自 Session） |
| `courseSave` 未说明学分校验 | docs/接口清单.md §3.1 | 补字段校验规则表：`credit` 0.5~10 含端点，非数值提示“学分必须是数字，例如 3 或 2.5”，超范围提示“学分必须在 0.5 ~ 10 之间” |
| README 部署说明 / 测试账号缺失 | README §五、§六 | 部署步骤与演示账号表已在正文；本节补充与 DEPLOY.md 的对应关系 |
| 提交信息不规范 | AI_LOG §7、本文件本节 | 从本轮起按 Conventional Commits 提交（`docs:` / `feat:` / `refactor:` / `fix:`） |
| AI_LOG 未更新到最新 | AI_LOG §3 | 补 2026-12-28 成绩统计模块、2026-12-30 文档整改与代码重构记录 |
| BCrypt 验证过程缺失 | AI_LOG §3.1 | 补密码加密的测试验证过程（同明文两次哈希不同、正确/错误密码校验、库内无明文） |
| 统计逻辑未抽 Service | `service/ScoreStatService`、`StatsAction`、`MyScoreAction` | 统计取数与汇总计算移入 Service，Action 只取参选页；及格线常量化，便于复用与单测 |
| 缺事务管理 | `util/DBUtil.inTransaction`、`StudentAction.add`、`EnrollAction.remove` | 新增手动事务工具，覆盖“录入学生 + 加入课程”“检查成绩 + 移出课程”两处关联写入 |

## 十、自动化测试

```bash
mvn test
```

| 测试类 | 用例数 | 覆盖内容 |
| --- | --- | --- |
| `service/ScoreStatServiceTest` | 8 | 无成绩返回空汇总、只统计已出成绩课程、及格线 60 含端点、小数平均不四舍五入、空行列表、及格判断边界、全部未录入识别、及格率分母 |
| `converter/ScoreConverterTest` | 8 | 整数、一位小数、全角数字、空串、字母报错、两位小数报错、负数转换、输出去掉末尾 0 |
| `util/PasswordHashTest` | 5 | 同明文两次哈希不同、哈希前缀与代价参数、正确密码通过、错误密码拒绝、默认代价 10 |

当前结果：`Tests run: 21, Failures: 0, Errors: 0, Skipped: 0`。手工用例与缺陷记录见 [docs/测试用例与报告.md](docs/测试用例与报告.md)。

## 十一、答辩交付材料

| 材料 | 位置 | 用途 |
| --- | --- | --- |
| 答辩 PPT | `docs/答辩/答辩PPT.pptx` | 陈述与设计说明（10 分钟答辩的前 3 分钟） |
| 演示脚本 | [docs/答辩/演示脚本.md](docs/答辩/演示脚本.md) | 系统演示（2 分 20 秒）与评委指定操作预案 |
| AI 使用说明 | [docs/答辩/AI使用说明.md](docs/答辩/AI使用说明.md) | AI 使用边界、分级原则、人工改造与验证证据 |
| 工程总结报告 | [docs/工程总结报告.md](docs/工程总结报告.md) | 项目复盘与量化指标 |

## 十二、分支模型与里程碑标签

分支模型：`main` 为集成与答辩分支，每个功能从 `feature/*` 或 `docs/*` 分支开发，走一次 PR 合入 `main`；课程设计周期短，未长期维护独立的 `dev` 分支，`main` 同时承担集成角色。

| 里程碑标签 | 含义 | 对应节点 |
| --- | --- | --- |
| `v0.1` | 需求冻结 | 需求文档、验收标准完成 |
| `v0.2` | 架构评审 | 架构与数据库文档、接口清单完成 |
| `v0.3` | 核心实现 | 五条主线跑通，统计抽 Service、事务补齐 |
| `v0.5` | 文档整改 | 按两版评语整改并推送 |
| `v1.0` | 答辩版本 | 自动化测试、部署验证、答辩材料齐全 |

已合并的功能分支与 PR 记录见仓库 Pull Requests 页面。
