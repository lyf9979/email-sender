# 📧 email-sender 项目说明文档

> 一个基于 **Spring Boot + Thymeleaf** 的“邮箱验证码发送服务”，支持 **中文/英文邮件模板**，并可通过独立模块复用发送能力。

---

## 1. 项目结构（多模块）

```text
email-sender
├─ api
│  ├─ src/main/java/com.email.sender
│  │  ├─ controller
│  │  │  └─ EmailController                 # 对外 REST 接口
│  │  ├─ service
│  │  │  └─ EmailVerificationService        # 验证码生成 + 模板渲染 + 调用发信
│  │  └─ Application                        # Spring Boot 启动类
│  ├─ src/main/resources
│  │  ├─ templates
│  │  │  ├─ email.html                      # 中文模板（Thymeleaf）
│  │  │  └─ email-en.html                   # 英文模板（Thymeleaf）
│  │  └─ bootstrap.yml                      # 配置（邮件、环境等）
│  └─ pom.xml
└─ common-sender
   ├─ src/main/java/com.email.sender
   │  ├─ config
   │  │  └─ EmailConfig                      # 读取 spring.mail 配置（支持刷新）
   │  └─ service
   │     └─ EmailService                     # 实际发送邮件（JavaMail/SMTP）
```

> 说明：
> - **api**：对外提供 HTTP 接口，负责“业务流程（生成验证码、渲染模板、调用发送）”。
> - **common-sender**：沉淀通用“发信能力”和“邮件配置”，可被其他服务复用。

---

## 2. 核心流程概览

当调用发送验证码接口时，服务端流程如下：

1. 接收 `username` 参数（目前仅作为接口输入；后续可用于查库获取用户邮箱）
2. 获取当前请求的语言环境 `Locale`（基于 `LocaleContextHolder.getLocale()`）
3. 生成 6 位验证码（纯数字）
4. 通过 Thymeleaf 渲染 HTML 邮件模板：
    - 中文：`templates/email.html`
    - 英文：`templates/email-en.html`
5. 调用 `EmailService.sendMail(...)` 通过 SMTP 发送邮件
6. （预留）将验证码写入 Redis 并设置过期时间（当前代码注释掉）

---

## 3. HTTP 接口说明（EmailController）

### 3.1 发送验证码

- **URL**：`POST /email/sendCode`
- **参数**：
    - `username`（String，必填）
- **返回**：`"sucess"`（注意：当前拼写为 `sucess`，不是 `success`）

示例（curl）：

```bash
curl -X POST "http://localhost:8080/email/sendCode?username=test"
```

> 语言环境：  
> 当前代码使用 `LocaleContextHolder.getLocale()` 判断中英文模板。  
> 你可以通过请求头 `Accept-Language` 控制语言，例如：
>
> ```bash
> curl -X POST "http://localhost:8080/email/sendCode?username=test" \
>   -H "Accept-Language: zh-CN"
> ```
>
> 或英文：
>
> ```bash
> curl -X POST "http://localhost:8080/email/sendCode?username=test" \
>   -H "Accept-Language: en-US"
> ```

---

## 4. 业务实现说明（EmailVerificationService）

### 4.1 校验邮箱

当前使用正则校验邮箱格式：

- 空值：抛出 `RuntimeException("email.empty")`
- 格式错误：抛出 `RuntimeException("common.email.formatError")`

> 备注：目前 email 写死为 `lyf997942321@gmail.com`，后续应从数据库按 username 查询真实邮箱。

### 4.2 生成验证码

- 默认生成 **6 位纯数字**
- 逻辑：`Random.nextInt(10)` 拼接

### 4.3 渲染 Thymeleaf 模板

渲染时写入模板变量：

| 变量名 | 含义 | 示例 |
|---|---|---|
| `verificationCode` | 验证码 | `123456` |
| `username` | 用户昵称（默认“尊敬的用户”） | `张三` |
| `expirationMinutes` | 有效期（分钟） | `5` |
| `siteName` | 站点/系统名称 | `RVM Management System` |

模板选择逻辑：
- `locale.getLanguage().equals("zh")` → `email.html`
- 否则 → `email-en.html`

---

## 5. 邮件模板说明（Thymeleaf）

### 5.1 中文模板：`templates/email.html`

- 使用响应式布局（移动端字体/间距优化）
- 展示：
    - `siteName`
    - `username`
    - `verificationCode`
    - `expirationMinutes`
- 结构：header / content / footer
- 样式：内联 CSS（兼容大部分邮箱客户端）

### 5.2 英文模板：`templates/email-en.html`

与中文模板结构一致，用于英文邮件发送。

---

## 6. 配置说明（EmailConfig）

`common-sender` 模块提供 `EmailConfig`：

- `@ConfigurationProperties(prefix = "spring.mail")`
- `@RefreshScope`（若配合 Spring Cloud Config / Nacos，可动态刷新）

建议在 `bootstrap.yml` / `application.yml` 配置：

```yaml
spring:
  mail:
    host: smtp.example.com
    port: 465
    username: your-email@example.com
    password: your-password-or-app-token
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
          ssl:
            enable: true
```

> ⚠️注意：邮箱密码强烈建议使用“应用专用密码 / 授权码”，不要用真实登录密码。

---

## 7. 运行方式（建议）

### 7.1 本地启动

1. 配置 `api/src/main/resources/bootstrap.yml` 的 `spring.mail.*`
2. 启动 `api` 模块的 `Application`
3. 调用接口：`POST /email/sendCode`

---

## 8. 当前代码中的 TODO（建议优先级）

### 8.1 功能完善
- [ ] 从数据库查询 `username -> email`
- [ ] 将验证码写入 Redis，并设置 TTL（例如 5 分钟）
- [ ] 增加“验证码校验接口”（verifyCode）

### 8.2 工程与安全
- [ ] Controller 返回值改为统一响应（如 `Result`），并修正拼写 `success`
- [ ] 异常改为业务异常体系（避免直接 RuntimeException）
- [ ] 增加限流/防刷（同 IP / 同邮箱发送频率限制）
- [ ] 发送邮件改为异步（避免接口阻塞）

### 8.3 国际化体验
- [ ] 使用 `MessageSource` + i18n 文案，而不是在代码里 if/else

---

## 9. 快速测试清单

- [ ] `Accept-Language: zh-CN` 发送中文邮件
- [ ] `Accept-Language: en-US` 发送英文邮件
- [ ] 邮箱为空/格式错误是否能正确抛出异常
- [ ] SMTP 配置错误时是否能输出日志 `发送邮件失败`

---

## 10. 你可以直接复用的点

- `common-sender` 模块可作为“通用邮件发送 SDK”
- `api` 模块可作为“验证码发送微服务”独立部署
- Thymeleaf 模板可扩展：注册、登录提醒、订单通知等

---

## 开源许可证

本项目采用 **Apache License 2.0** 开源许可证。

完整条款请查看仓库根目录的 `LICENSE` 文件。
