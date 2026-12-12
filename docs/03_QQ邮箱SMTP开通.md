# QQ 邮箱 SMTP 开通与测试指南

目标：管理员发货后，网站通过 QQ 邮箱向顾客发送真实通知邮件。

**SMTP 使用的是授权码，不是 QQ 密码。授权码不要发到聊天中，不要写进 `application.yml`，不要提交 GitHub。**

## 一、准备邮箱

如果已有 QQ 号，通常可直接使用 `QQ号@qq.com`：

1. 打开 https://mail.qq.com/ 。
2. 使用 QQ 扫码或账号登录。
3. 按页面提示完成邮箱开通和绑定手机。
4. 准备一个用于接收发货通知的私人邮箱；可以使用另一个邮箱，也可以使用同一 QQ 邮箱进行自发自收测试。

若没有 QQ 邮箱，也可以注册 163 邮箱并使用其 SMTP 服务，但服务器地址、端口和授权码入口需按 163 官方页面调整。本项目默认示例使用 QQ 邮箱。

## 二、开启 SMTP 并生成授权码

QQ 邮箱新版网页入口如下：

1. 登录 QQ 邮箱网页版。
2. 点击右上角头像或“设置”。
3. 进入“账号与安全”→“安全设置”。
4. 找到 `POP3/IMAP/SMTP/Exchange/CardDAV/CalDAV 服务`。
5. 选择 SMTP 相关服务，点击“开启服务”。
6. 按页面提示扫码或发送验证短信。
7. 点击“生成授权码”，获得 16 位客户端授权码。
8. 把授权码临时保存在自己的密码管理器或本机私密位置，稍后只填写到环境变量中。

如果页面布局不同，可在设置页面搜索“SMTP”或“授权码”。不要关闭 SMTP 服务或重复生成授权码，否则旧授权码可能失效。

## 三、本地 PowerShell 配置

进入项目目录后，在同一个 PowerShell 窗口执行：

```powershell
$env:MAIL_HOST="smtp.qq.com"
$env:MAIL_PORT="465"
$env:MAIL_USERNAME="你的完整QQ邮箱@qq.com"
$env:MAIL_FROM="你的完整QQ邮箱@qq.com"
$env:MAIL_PASSWORD="你的16位SMTP授权码"
```

注意：

- `MAIL_USERNAME` 与 `MAIL_FROM` 建议保持一致，避免发件人身份校验失败。
- `MAIL_PASSWORD` 填授权码，不能填 QQ 登录密码。
- 这些命令只影响当前 PowerShell；窗口关闭后需要重新设置。
- 不要为图省事把授权码写入 `application.yml`。

启动：

```powershell
mvn spring-boot:run
```

## 四、完整邮件测试

1. 注册新顾客，邮箱填写能实际收信的地址。
2. 添加商品到购物车并提交订单。
3. 在订单详情点击“模拟支付”。
4. 注销顾客，登录管理员 `admin`。
5. 打开“订单管理”→对应订单→“确认发货并发送邮件”。
6. 页面显示“已发货”后，检查收件箱和垃圾邮件。
7. 邮件主题应为：`【校园文创商城】订单已发货：订单号`。
8. 保存发件记录和网站已发货状态的真实截图，供实验报告使用。

代码设计为：邮件发送成功后才把订单改为“已发货”。发送失败时事务回滚，订单仍保持“已付款，待发货”，避免页面显示已发货但实际未发邮件。

## 五、服务器配置

在服务器上编辑私密文件：

```bash
sudo nano /etc/campus-shop.env
```

确认包含：

```ini
MAIL_HOST=smtp.qq.com
MAIL_PORT=465
MAIL_USERNAME=你的完整QQ邮箱@qq.com
MAIL_FROM=你的完整QQ邮箱@qq.com
MAIL_PASSWORD=你的16位SMTP授权码
```

保存后重启：

```bash
sudo systemctl restart campus-shop
sudo journalctl -u campus-shop -n 50 --no-pager
```

云服务器只需允许向外部 SMTP 服务器发起 465 出站连接，不需要在安全组开放入站 25、465 或 587。

## 六、常见错误

### 1. `535 Authentication failed` 或“用户名密码错误”

- 检查是否误用了 QQ 密码；
- 检查邮箱地址是否完整；
- 检查 SMTP 服务是否仍开启；
- 重新生成授权码并更新环境变量；
- 确认没有多余空格。

### 2. `Could not connect to SMTP host` 或连接超时

- 检查网络是否允许访问 `smtp.qq.com:465`；
- 检查服务器 DNS 和出站防火墙；
- 不要把入站安全组与出站连接混淆；
- 稍后重试，仍失败时保留完整日志。

### 3. 发件人被拒绝

- 让 `MAIL_FROM` 与 `MAIL_USERNAME` 完全一致；
- 不要伪装成其他邮箱地址发件。

### 4. 页面报“尚未配置发件邮箱”

- 当前启动终端没有设置 `MAIL_FROM`／`MAIL_USERNAME`；
- 或服务器 `/etc/campus-shop.env` 缺少配置；
- 修改后需要重启应用。

### 5. 邮件进入垃圾箱

课程测试中可以查看垃圾箱并标记“不是垃圾邮件”。不要短时间内大量重复发送，以免触发反垃圾邮件限制。
