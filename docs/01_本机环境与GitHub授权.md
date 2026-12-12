# 本机环境与 GitHub 授权指南

适用电脑：Windows。目标：让项目能够编译、连接 MySQL，并由 Kimi 在本机修改后推送到陈天佑的 GitHub 仓库。

**安全原则：不要在聊天中发送 GitHub 密码、Personal Access Token、数据库 root 密码或邮箱授权码。授权时只在 GitHub 官方页面或本机终端中输入。**

## 一、先安装 JDK 17

1. 打开 Adoptium 官方下载页：https://adoptium.net/temurin/releases 。
2. 依次选择：
   - Operating System：`Windows`；
   - Architecture：`x64`（绝大多数 Intel／AMD 电脑）；
   - Package Type：`JDK`；
   - Version：`17 - LTS`；
   - Installer：`.msi`。
3. 下载后双击 MSI。
4. 安装界面保持默认路径即可。
5. 在“自定义安装／功能”页面确认启用：
   - `Add to PATH`；
   - `Set JAVA_HOME variable`。
6. 安装完成后，关闭原来的 PowerShell，再打开一个新的 PowerShell。
7. 验证：

```powershell
java -version
javac -version
```

两条命令都应显示 17.x 版本。如果提示“不是内部或外部命令”，不要继续安装其他软件，先检查 JDK 安装时是否添加了 PATH。

## 二、安装 Maven

### 方法 A：使用安装器（如果电脑有 winget）

新开 PowerShell，执行：

```powershell
winget install Apache.Maven
```

### 方法 B：手动配置（没有 winget 时）

1. 打开 Maven 官方下载页：https://maven.apache.org/download.cgi 。
2. 在 Files 区域下载 Windows 使用的 **Binary zip archive**，例如 `apache-maven-3.10.3-bin.zip`；不要下载带 `src` 的源码包，也不需要下载校验和或签名文件。
3. 在 C 盘新建 `C:\Tools`。
4. 解压 ZIP，把里面的目录重命名为 `maven`，最终应存在：`C:\Tools\maven\bin\mvn.cmd`。
5. 按 `Win + S`，搜索并打开“编辑账户的环境变量”。
6. 在“用户变量”中找到 `Path`，点击“编辑”→“新建”，加入：

```text
C:\Tools\maven\bin
```

7. 再新建用户变量：
   - 变量名：`MAVEN_HOME`；
   - 变量值：`C:\Tools\maven`。
8. 关闭并重新打开 PowerShell，验证：

```powershell
mvn -version
```

输出中应同时出现 Maven 版本和 Java 17。

## 三、安装 MySQL 8.0

1. 打开官方安装器页面：https://dev.mysql.com/downloads/installer/ 。
2. 选择 MySQL Installer 8.0 的 Windows Full Bundle（体积较大的安装包）。MySQL 官方说明 8.0 是仍提供完整 MySQL Installer 的版本系列。
3. 如果页面要求登录 Oracle 账号，可点击下方的 `No thanks, just start my download`。
4. 运行安装器，选择 `Custom`。
5. 在可选产品中加入：
   - MySQL Server 8.0.x；
   - MySQL Workbench 8.0.x（图形化数据库工具）；
   - MySQL Shell 8.0.x（可选）。
6. 点击 Next／Execute 安装。
7. 服务器配置页建议如下：

| 配置项 | 选择 |
|---|---|
| Config Type | Development Computer |
| Connectivity | TCP/IP |
| Port | 3306 |
| X Protocol Port | 33060，保持默认 |
| Open Windows Firewall | 本机实验可不勾选 |
| Authentication Method | Use Strong Password Encryption |
| Windows Service | 勾选，服务名 MySQL80 |
| Start Service at System Startup | 勾选 |

8. 设置 root 密码。使用自己能记住的独立密码，**不要发到聊天中，也不要写进项目文件**。
9. 后续页面点击 Next／Execute／Finish，直到服务启动成功。
10. 打开 MySQL Workbench，点击本机 `Local Instance MySQL80`，输入 root 密码。
11. 新建 SQL 标签页，执行以下语句。执行前把“请替换为独立应用密码”改成自己的密码，应用账号与 root 密码不要相同：

```sql
CREATE DATABASE campus_shop
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER 'campus_app'@'localhost'
  IDENTIFIED BY '请替换为独立应用密码';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP, REFERENCES
ON campus_shop.* TO 'campus_app'@'localhost';

FLUSH PRIVILEGES;
```

12. 在 PowerShell 中仅为当前终端设置应用数据库口令：

```powershell
$env:DB_PASSWORD="上一步设置的 campus_app 密码"
```

13. 验证 MySQL 服务：

```powershell
Get-Service MySQL80
```

`Status` 应为 `Running`。

## 四、安装并授权 GitHub CLI

GitHub CLI 能把登录凭据安全地交给 Git 使用，适合让 Kimi 在本机执行 clone、commit 和 push，而不需要知道你的 GitHub 密码。

### 方法 A：使用 winget（推荐）

在 PowerShell 中执行：

```powershell
winget install --id GitHub.cli --exact --source winget
```

### 方法 B：使用 MSI 安装器

1. 打开官方页面：https://cli.github.com/ 。
2. 下载并安装 Windows x64 MSI。

### 安装后的授权步骤

1. 关闭并重新打开 PowerShell，验证：

```powershell
gh --version
```

2. 启动浏览器授权：

```powershell
gh auth login --hostname github.com --git-protocol https --web
```

3. 终端会显示一次性设备码并打开浏览器。若浏览器没有自动打开，复制终端给出的网址，手动打开。
4. 确认浏览器中登录的是 `cty367`，输入设备码，点击 `Authorize github`。
5. 回到终端，让 Git 使用这次登录：

```powershell
gh auth setup-git
gh auth status
```

`gh auth status` 应显示 `github.com` 和账号 `cty367`。

6. 告诉 Kimi“GitHub 授权已完成”即可。**目前不要手动 clone 或删除工作区中的项目目录**，Kimi 会保留已写代码并把远程 README 历史合并进来。

## 五、当前 Git 网络错误如何处理

本机此前出现：

```text
CRYPT_E_NO_REVOCATION_CHECK
SSL peer certificate or SSH remote key was not OK
```

这通常不是账号权限问题，而是校园网、代理、证书检查或网络出口造成的 TLS 连接问题。

按以下顺序处理：

1. 确认系统日期、时间和时区正确。
2. 用同一浏览器打开 https://github.com ，确认网页能正常访问。
3. 如果正在使用校园网，临时切换手机热点，再运行：

```powershell
gh auth status
git ls-remote https://github.com/cty367/campus-culture-shop.git
```

4. 如果热点正常而校园网失败，说明网络出口需要调整。若你本来就在使用代理软件，可以在代理软件中查看“允许局域网／系统代理”和实际 HTTP 端口，再配置 Git；端口只是示例，必须替换：

```powershell
git config --global http.proxy http://127.0.0.1:你的实际端口
```

5. 如果没有使用代理，不要添加上面的代理命令。
6. **不要设置 `http.sslVerify=false`，也不要长期关闭证书检查。**这会让 Git 无法可靠识别真正的 GitHub 服务器。

## 六、第一次本地运行（由 Kimi 陪你执行）

进入项目：

```powershell
Set-Location "C:\Users\chentianyou\Desktop\网络应用架构实验\campus-culture-shop"
```

在当前 PowerShell 设置本地变量（替换尖括号内容，不要保留尖括号）：

```powershell
$env:DB_PASSWORD="<campus_app 数据库密码>"
$env:DEMO_ENABLED="true"
$env:ADMIN_PASSWORD="<自定管理员测试口令>"
$env:DEMO_USER_PASSWORD="<自定顾客测试口令>"
```

暂时不配置邮箱也可以启动；发货邮件需要后续 SMTP 指南中的变量。

编译测试并运行：

```powershell
mvn test
mvn spring-boot:run
```

浏览器打开：http://localhost:8080 。

- 管理员：`admin`，口令为 `ADMIN_PASSWORD`。
- 顾客：`student`，口令为 `DEMO_USER_PASSWORD`。

如果 `mvn test` 失败，把完整错误信息保留在终端中并告诉 Kimi，不要反复修改配置文件。
