# 支付宝 Java 21 + Spring Boot + React Demo

这是一个前后端分离的支付宝支付 demo：

- 后端：Java 21、Spring Boot 3.5.14、支付宝官方 Java SDK
- 前端：React、Vite、TypeScript
- Android：Kotlin 原生 App Demo
- 默认支付宝网关：沙箱环境

项目只用于演示接入链路，不包含真实订单系统、数据库、退款或生产级风控。

## 目录

```text
alipay-fullstack-demo/
  backend/   Spring Boot API
  frontend/  React test UI
  android/   Kotlin Android demo
```

## 后端配置

复制示例配置后填写沙箱应用参数：

```bash
cd backend
cp src/main/resources/application-example.yml src/main/resources/application-local.yml
```

启动时带上 `local` profile：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

关键配置项：

- `alipay.app-id`：支付宝沙箱应用 ID
- `alipay.merchant-private-key`：应用私钥，使用 PKCS8 格式
- `alipay.alipay-public-key`：支付宝公钥，不是应用公钥
- `alipay.notify-url`：异步通知地址，本地调试需要公网可访问地址
- `alipay.return-url`：同步回跳地址，默认 `http://localhost:8080/api/alipay/return`
- `app.frontend-base-url`：前端地址，默认 `http://localhost:5173`

也可以使用环境变量覆盖：

```bash
export ALIPAY_APP_ID=your-sandbox-app-id
export ALIPAY_MERCHANT_PRIVATE_KEY=your-pkcs8-private-key
export ALIPAY_PUBLIC_KEY=your-alipay-public-key
export ALIPAY_NOTIFY_URL=https://your-public-domain.example.com/api/alipay/notify
```

## Web 前端启动

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

访问：

```text
http://localhost:5173
```

## 接口

- `POST /api/alipay/pay`：创建电脑网站支付表单
- `POST /api/alipay/app-pay`：创建 App 支付 `orderInfo`
- `POST /api/alipay/notify`：支付宝异步通知验签入口
- `GET /api/alipay/return`：支付宝同步回跳入口，会重定向到 React 结果页
- `GET /api/alipay/query/{outTradeNo}`：查询订单状态

## Android Demo 启动

Android 工程位于 `android/`，默认用模拟器访问本机后端：

```text
http://10.0.2.2:8080
```

构建前提：

- 安装 Android SDK 和一个可启动的模拟器
- 本项目默认从 `android/app/libs/` 读取支付宝 Android SDK
- 当前 demo 已按官方坐标 `com.alipay.sdk:alipaysdk-android` 接入本地 AAR
- 如果需要替换版本，继续把新的官方 `aar/jar` 放到 `android/app/libs/` 即可

如果需要覆盖后端地址，可以在构建时传入：

```bash
cd android
./gradlew assembleDebug -PapiBaseUrl=http://10.0.2.2:8080
```

Android App 页面支持：

- 创建订单并调用 `POST /api/alipay/app-pay`
- 展示 `orderInfo` 获取状态
- 通过官方支付宝 Android SDK 发起支付
- 展示 `resultStatus`、`memo`、`result`
- 当 `resultStatus` 为 `9000`、`8000`、`6004` 时自动调用后端查询接口确认最终状态
- 也可以手动调用后端查询接口查看最终订单状态

SDK 来源：

- 官方文档页：`https://opendocs.alipay.com/open/04km1h`
- 当前接入方式：本地 `android/app/libs/*.aar`
- SDK 二进制已加入 `.gitignore`，默认不提交仓库

## 联调流程

1. 在支付宝开放平台沙箱中获取应用 ID、应用私钥、支付宝公钥。
2. 填写 `application-local.yml` 或环境变量。
3. 启动后端 `http://localhost:8080`。
4. 启动前端 `http://localhost:5173`。
5. 在 React 页面测试电脑网站支付，或在 Android App 中测试 App 支付。
6. Web 会跳转到支付宝沙箱收银台；Android 会调用支付宝 SDK。
7. Android SDK 的同步返回只用于界面提示，最终仍以后端订单查询或异步通知为准。
8. 支付完成后使用订单查询功能查看支付宝侧交易状态。

### Android 真机联调

模拟器访问本机后端使用：

```text
http://10.0.2.2:8080
```

真机联调时，需要把 Android 构建地址改成开发机局域网 IP，例如：

```bash
cd android
./gradlew assembleDebug -PapiBaseUrl=http://192.168.1.10:8080
```

然后在已经登录支付宝沙箱 App 的 Android 真机上安装 APK，完成真实支付。

异步通知不能直接打到本地 `localhost`，需要使用公网转发工具或部署到公网测试环境，并把 `ALIPAY_NOTIFY_URL` 配成公网地址。

## 生产化注意事项

真实业务不能只照搬 demo，需要至少补齐：

- 订单落库和状态机
- 异步通知幂等处理
- 金额、商户订单号、应用 ID 校验
- 通知重放防护
- 密钥托管和配置加密
- 日志脱敏
- 退款、关闭订单、对账等业务能力
