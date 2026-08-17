# 三角洲行动护航点单系统

微信小程序 + Java Spring Boot 后端，为三角洲行动玩家提供护航下单服务。

## 项目结构

```
ryglstudio/
├── backend/                    # Java 后端（Spring Boot）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/rygl/
│       │   ├── RyglApplication.java       # 启动类
│       │   ├── config/
│       │   │   ├── CorsConfig.java        # 跨域配置
│       │   │   └── WechatConfig.java      # 微信配置
│       │   ├── controller/
│       │   │   ├── UserController.java    # 用户接口
│       │   │   ├── ServiceController.java # 服务接口
│       │   │   └── OrderController.java   # 订单接口
│       │   ├── entity/
│       │   │   ├── User.java
│       │   │   ├── ServiceItem.java
│       │   │   └── Order.java
│       │   ├── mapper/                    # MyBatis映射
│       │   ├── service/                   # 业务逻辑
│       │   └── dto/                       # 数据传输对象
│       └── resources/
│           ├── application.yml            # 配置文件
│           └── mapper/                    # SQL XML映射
├── miniprogram/                # 微信小程序前端
│   ├── app.js / app.json / app.wxss
│   ├── pages/
│   │   ├── index/              # 服务大厅（首页）
│   │   ├── login/              # 登录页面
│   │   ├── service-detail/     # 服务详情
│   │   ├── order-create/       # 提交订单
│   │   ├── orders/             # 我的订单
│   │   ├── order-detail/       # 订单详情
│   │   └── user/               # 用户中心
│   └── utils/api.js            # API封装
└── sql/
    └── init.sql                # 数据库初始化脚本
```

## 快速开始

### 1. 数据库初始化

```bash
mysql -u root -p123456 < sql/init.sql
```

或在 Navicat/DBeaver 中执行 `sql/init.sql`。

### 2. 启动后端服务

**方式一：使用 Maven**

```bash
cd backend
mvn spring-boot:run
```

**方式二：使用 IDE（推荐 IntelliJ IDEA）**

1. 用 IDEA 打开 `backend` 目录
2. 等待 Maven 依赖下载完成
3. 运行 `RyglApplication.java` 的 main 方法

后端启动后访问：`http://localhost:8080`

### 3. 配置微信小程序

1. 下载 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 用开发者工具打开 `miniprogram` 目录
3. 修改 `project.config.json` 中的 `appid` 为你自己的小程序 AppID
4. 修改 `backend/src/main/resources/application.yml` 中的微信配置：
   ```yaml
   wechat:
     miniapp:
       appid: wx_your_appid_here
       secret: your_secret_key_here
   ```

**注意：** 如果暂时没有微信小程序 AppID，后端会自动降级为开发模式（使用 code 的 MD5 作为 openid），仍可正常测试业务功能。

### 4. TabBar 图标

需要在 `miniprogram/images/` 目录下放置以下图标文件：
- `tab-home.png` / `tab-home-active.png`
- `tab-order.png` / `tab-order-active.png`
- `tab-user.png` / `tab-user-active.png`

建议图标尺寸：81px × 81px，可在 iconfont.cn 或 flaticon.com 下载。

## API 接口文档

### 用户模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/user/login | 微信登录 |
| GET | /api/user/info | 获取用户信息 |
| PUT | /api/user/info | 更新用户信息 |

### 服务模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/service/list | 服务列表（支持 category/keyword 筛选） |
| GET | /api/service/{id} | 服务详情 |

### 订单模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/order/create | 创建订单 |
| POST | /api/order/pay/{orderId} | 支付订单 |
| GET | /api/order/list | 订单列表（支持 status 筛选） |
| GET | /api/order/{orderId} | 订单详情 |
| POST | /api/order/{orderId}/cancel | 取消订单 |

## 技术栈

### 后端
- **Spring Boot 2.7.18** - 主框架
- **MyBatis** - ORM 框架
- **MySQL 8.0** - 数据库
- **Druid** - 数据库连接池
- **Hutool** - 工具库
- **Lombok** - 代码简化

### 前端
- **微信小程序原生框架**
- **ES6** `async/await` 风格接口调用

## 业务功能

1. **服务大厅** - 按分类浏览护航/教学/带打BOSS/任务服务，支持搜索
2. **下单流程** - 选择服务 → 填写游戏信息 → 提交订单
3. **订单管理** - 查看全部/待支付/已支付/护航中/已完成订单
4. **模拟支付** - 扣除账户余额完成支付
5. **用户系统** - 微信一键登录、个人信息管理
6. **深色主题** - 军事风格 UI 设计

## 开发模式说明

由于尚未配置真实微信小程序 AppID，系统做了以下兼容处理：

- **微信登录**：调用微信 `jscode2session` 接口失败时，自动降级使用 code 的 MD5 作为 openid
- **支付功能**：使用账户余额模拟支付，未接入真实微信支付
- 接入真实 AppID 后，只需修改 `application.yml` 中的 `wechat.miniapp` 配置即可
