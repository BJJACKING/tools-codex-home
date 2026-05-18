# Alipay Fullstack Demo 图文说明

![Alipay Fullstack Demo](./assets/alipay-fullstack-demo-cover.png)

## 项目概览

`alipay-fullstack-demo` 是一个前后端分离的支付宝沙箱支付演示项目。它用 React 提供测试页面，用 Spring Boot 封装支付宝电脑网站支付能力，目标是跑通从创建订单、跳转支付宝沙箱收银台、完成付款、同步回跳、订单查询的完整链路。

当前 demo 已验证电脑网站支付链路可以成功完成沙箱付款。异步通知接口也已实现，但本地 `localhost` 不能被支付宝公网回调，所以需要公网地址或内网穿透后才能完整验证 `/api/alipay/notify`。

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 后端 | Java 21, Spring Boot 3.5.14, Maven |
| 支付 SDK | `com.alipay.sdk:alipay-sdk-java:4.40.748.ALL` |
| 前端 | React, Vite, TypeScript |
| 支付环境 | 支付宝开放平台沙箱 |
| 默认端口 | 后端 `8080`, 前端 `5173` |

## 项目结构

```text
alipay-fullstack-demo/
  backend/
    src/main/java/com/example/alipaydemo/
      config/        支付宝配置、客户端配置、跨域配置
      controller/    支付、通知、回跳、查询接口
      dto/           请求与响应模型
      service/       支付宝 SDK 调用与验签逻辑
    src/main/resources/
      application.yml
      application-example.yml
      application-local.yml  本地密钥配置，已忽略
  frontend/
    src/main.tsx     支付测试页与结果页
  docs/
    assets/
```

## 整体架构

```mermaid
flowchart LR
    User["测试用户/买家"] --> React["React 测试前端<br/>localhost:5173"]
    React -->|POST /api/alipay/pay| Backend["Spring Boot 后端<br/>localhost:8080"]
    Backend -->|AlipayTradePagePayRequest| SDK["支付宝 Java SDK"]
    SDK -->|生成支付表单 HTML| Backend
    Backend -->|formHtml| React
    React -->|提交表单| Cashier["支付宝沙箱收银台"]
    Cashier -->|同步回跳| Return["GET /api/alipay/return"]
    Return -->|302| Result["React 支付结果页"]
    React -->|GET /api/alipay/query/{outTradeNo}| Backend
    Backend -->|alipay.trade.query| AlipayAPI["支付宝沙箱 OpenAPI"]
    AlipayAPI -->|TRADE_SUCCESS 等状态| Backend
```

## 支付主流程

```mermaid
sequenceDiagram
    autonumber
    participant U as 用户
    participant F as React 前端
    participant B as Spring Boot 后端
    participant A as 支付宝沙箱

    U->>F: 输入订单号、标题、金额
    F->>B: POST /api/alipay/pay
    B->>A: pageExecute(alipay.trade.page.pay)
    A-->>B: 返回支付表单 HTML
    B-->>F: { formHtml }
    F->>A: 注入并提交支付表单
    A-->>U: 展示沙箱收银台
    U->>A: 输入支付密码并确认付款
    A->>B: GET /api/alipay/return 同步回跳
    B-->>F: 302 到 /payment-result
    F->>B: GET /api/alipay/query/{outTradeNo}
    B->>A: 查询订单状态
    A-->>B: TRADE_SUCCESS
    B-->>F: 展示支付成功状态
```

## 接口说明

### 创建支付

`POST /api/alipay/pay`

请求示例：

```json
{
  "outTradeNo": "DEMO2026050800514843NOMH",
  "subject": "支付宝电脑网站支付测试订单",
  "totalAmount": "0.01"
}
```

响应示例：

```json
{
  "formHtml": "<form name=\"punchout_form\" ...>...</form>"
}
```

后端内部使用：

- `AlipayTradePagePayRequest`
- `AlipayTradePagePayModel`
- `product_code = FAST_INSTANT_TRADE_PAY`
- `alipayClient.pageExecute(request)`

### 同步回跳

`GET /api/alipay/return`

支付宝付款后会把用户浏览器带回这个地址。后端不会在这里判定最终支付成功，只会把支付宝回跳参数编码后重定向到前端结果页。

关键点：

- 同步回跳只用于展示。
- 最终支付状态要以异步通知或主动查询为准。
- 回跳参数里有 RSA 签名，重定向时必须正确 URL 编码。

### 异步通知

`POST /api/alipay/notify`

后端使用 `AlipaySignature.rsaCheckV1` 验签。验签通过且 `trade_status` 为下面任一状态时，返回 `success`：

- `TRADE_SUCCESS`
- `TRADE_FINISHED`

本地调试限制：

- 支付宝无法回调 `localhost`。
- 需要配置公网可访问的 `notify-url`。
- 可以使用 ngrok、内网穿透或临时部署环境。

### 查询订单

`GET /api/alipay/query/{outTradeNo}`

用于主动查询支付宝侧订单状态。我们已用它验证成功付款后返回：

```json
{
  "outTradeNo": "DEMO2026050800514843NOMH",
  "tradeNo": "2026050822001401440508223562",
  "tradeStatus": "TRADE_SUCCESS",
  "totalAmount": "0.01"
}
```

## 配置与密钥

本地真实密钥放在：

```text
backend/src/main/resources/application-local.yml
```

这个文件已加入 `.gitignore`，不要提交。

示例配置放在：

```text
backend/src/main/resources/application-example.yml
```

关键配置项：

| 配置 | 说明 |
| --- | --- |
| `alipay.app-id` | 沙箱应用 APPID |
| `alipay.merchant-private-key` | 应用私钥，PKCS8 格式 |
| `alipay.alipay-public-key` | 支付宝公钥，不是应用公钥 |
| `alipay.notify-url` | 异步通知地址，需要公网可访问 |
| `alipay.return-url` | 同步回跳地址 |
| `app.frontend-base-url` | React 前端地址 |

## 启动方式

后端：

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

前端：

```bash
cd frontend
npm install
npm run dev
```

访问：

```text
http://localhost:5173
```

## 已验证结果

本次沙箱联调已验证：

| 场景 | 结果 |
| --- | --- |
| 前端创建订单 | 通过 |
| 后端生成支付表单 | 通过 |
| 跳转支付宝沙箱登录/收银台 | 通过 |
| 买家账号余额付款 | 通过 |
| 同步回跳 | 通过 |
| 主动查询订单 | `TRADE_SUCCESS` |
| 异步通知 | 代码已实现，本地未验证公网回调 |

成功订单示例：

```text
outTradeNo: DEMO2026050800514843NOMH
tradeNo: 2026050822001401440508223562
tradeStatus: TRADE_SUCCESS
totalAmount: 0.01
```

## 关键排查经验

```mermaid
flowchart TD
    A["支付跳转失败"] --> B{"后端 pay 接口是否 200?"}
    B -->|否| C["检查 app-id、私钥、公钥、SDK 错误信息"]
    B -->|是| D{"支付宝是否报 isv.invalid-signature?"}
    D -->|是| E["应用私钥与沙箱应用公钥不匹配"]
    D -->|否| F{"是否进入登录页但 goto 指向 /error?"}
    F -->|是| G["先登录买家账号，再重新从前端发起支付"]
    F -->|否| H{"是否进入收银台?"}
    H -->|是| I["输入沙箱支付密码完成付款"]
    H -->|否| J["检查沙箱产品权限、网关地址、账号类型"]
```

本次排查的关键点：

- `alipay-public-key` 必须填支付宝公钥，不是应用公钥。
- 应用私钥必须与沙箱控制台当前 APPID 的应用公钥匹配。
- 买家付款必须使用沙箱买家账号，不能用商家账号。
- 登录前旧 `goto=/error` 链路可能残留，登录后应重新从前端发起支付。
- 后端应检查 `AlipayTradePagePayResponse.isSuccess()`，否则错误 JSON 可能被误当成支付表单。

## App 支付扩展说明

当前 demo 是电脑网站支付，适合 Web 页面。iOS 和 Android App 不应直接使用这个接口跳网页表单，而应新增 App 支付接口：

```text
POST /api/alipay/app-pay
```

后端需要改用：

- `AlipayTradeAppPayRequest`
- `product_code = QUICK_MSECURITY_PAY`
- 返回 `orderInfo` 给移动端

移动端拿到 `orderInfo` 后用支付宝 App SDK 调起支付宝客户端。最终支付结果仍应以后端异步通知或订单查询为准。

## 生产化注意事项

这个 demo 不能直接作为生产支付系统使用。正式上线至少需要补齐：

- 订单落库与状态机
- 金额校验，避免前端篡改金额
- 支付通知幂等处理
- 通知重放防护
- 订单超时关闭
- 退款与对账
- 日志脱敏
- 密钥托管与配置加密
- 支付宝回调 IP、应用 ID、卖家 ID 等校验

