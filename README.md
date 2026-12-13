# 校园文创商城

## 学生信息

- 姓名：陈天佑
- 学号：202430450279
- 班级：计算机科学与技术一班

## 项目说明

本项目是一个基于 B/S 架构的在线购物网站，实现顾客注册登录、商品浏览查询、购物车、模拟支付、订单历史、发货邮件，以及管理端的商品、订单、销售统计、客户与行为日志管理。

> 支付功能为课程实验中的模拟支付，不发生真实资金交易；发货通知使用真实 SMTP 邮件服务。

## 技术栈

- Java 17
- Spring Boot 3.5.x（Jakarta EE 包名）
- Spring MVC、Thymeleaf
- Spring Data JPA、Hibernate
- MySQL 8.0
- Maven
- JUnit 5、Spring Boot Test

## 项目结构

```text
src/main/java/com/cty/campusshop/
├── config/       拦截器、密码编码器、初始化数据
├── controller/   接收浏览器请求并返回页面
├── entity/       用户、商品、购物车、订单、日志等数据库实体
├── repository/   数据库访问接口
├── service/      注册、购物车、订单、邮件、统计等业务规则
└── dto/          会话和统计数据等传输对象
src/main/resources/
├── templates/    Thymeleaf 页面
├── static/       CSS 与商品插图
└── application.yml
src/test/         自动化测试
```

## 本地运行

### 1. 准备环境

安装 JDK 17、Maven 3.9+ 和 MySQL 8.0，并创建数据库账号：

```sql
CREATE DATABASE campus_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'campus_app'@'localhost' IDENTIFIED BY '请替换为你的数据库密码';
GRANT ALL PRIVILEGES ON campus_shop.* TO 'campus_app'@'localhost';
FLUSH PRIVILEGES;
```

### 2. 设置环境变量

在 PowerShell 中设置，以下值仅保存在当前终端，不会写入仓库：

```powershell
$env:DB_PASSWORD="你的数据库密码"
$env:MAIL_USERNAME="你的QQ邮箱@qq.com"
$env:MAIL_FROM="你的QQ邮箱@qq.com"
$env:MAIL_PASSWORD="你的SMTP授权码"
$env:DEMO_ENABLED="true"
$env:ADMIN_PASSWORD="自行设置管理员测试口令"
$env:DEMO_USER_PASSWORD="自行设置顾客测试口令"
```

未配置邮件变量时，网站其他功能仍可运行，但发货操作会因邮件未配置而失败。

### 3. 启动

```powershell
mvn spring-boot:run
```

访问 `http://localhost:8080`。启用演示数据后，测试账号为 `admin` 和 `student`，口令由上述环境变量决定。

## 在线部署与测试账户

- 公网地址：http://120.25.195.49
- 管理员：`admin`／`ShopAdmin@2026`
- 演示顾客：`student`／`ShopStudent@2026`
- 在线验收顾客：`cloudtest2026`／`CloudTest@2026`

网站已部署到阿里云 ECS（Ubuntu 24.04），使用 Nginx 反向代理、MySQL 8.0 和 systemd 开机启动。上述账户仅用于课程测试；数据库密码、服务器登录密码和 SMTP 授权码不公开。

## 测试与打包

```powershell
mvn test
mvn clean package
java -jar target/campus-culture-shop-1.0.0.jar
```
