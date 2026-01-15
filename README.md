# 苍穹外卖 Sky Take-Out

面向餐饮外卖场景的 Spring Boot 单体应用，分为**管理端（商家后台）**与**用户端（顾客点餐）**两条业务线，覆盖员工管理、菜品套餐维护、购物车、下单支付、订单流转与营业数据统计的完整闭环。

## 技术栈

| 层次 | 选型 |
|------|------|
| 基础框架 | Spring Boot 2.7.3、Spring MVC |
| 持久层 | MyBatis、MySQL 8、Druid 连接池 |
| 缓存 | Redis（店铺营业状态、购物车） |
| 认证 | JWT（管理端与用户端双令牌体系） |
| 实时通信 | WebSocket（来单提醒、客户催单） |
| 文件存储 | 阿里云 OSS |
| 支付 | 微信支付 SDK |
| 接口文档 | Knife4j |
| 其他 | Lombok、Fastjson、AOP、Spring Task |

## 项目结构

```
sky-take-out
├── sky-common      通用层：工具类、常量、异常、配置属性、JWT、OSS 客户端
├── sky-pojo        实体层：Entity、DTO、VO
└── sky-server      业务层：Controller、Service、Mapper、拦截器、任务、WebSocket
    ├── controller/admin    管理端接口（9 个）
    ├── controller/user     用户端接口（8 个）
    ├── controller/noytify  支付回调
    ├── annotation/aspect   公共字段自动填充
    ├── interceptor         JWT 登录校验
    ├── task                定时任务
    └── websocket           来单提醒
```

代码规模：141 个 Java 类，11 个 MyBatis Mapper XML。

## 功能清单

**管理端**

| 模块 | 能力 |
|------|------|
| 员工管理 | 登录、新增、分页查询、启用禁用、编辑 |
| 分类管理 | 分类的增删改查、启用禁用、按类型查询 |
| 菜品管理 | 菜品增删改查、口味维护、起售停售、按条件分页 |
| 套餐管理 | 套餐增删改查、套餐菜品关联、起售停售 |
| 订单管理 | 接单、拒单、取消、派送、完成、各状态条件搜索 |
| 数据统计 | 营业额、用户、订单统计，销量 Top10 |
| 工作台 | 今日数据概览、订单管理、菜品与套餐总览 |
| 店铺管理 | 营业状态设置与查询 |
| 通用 | 文件上传 |

**用户端**

| 模块 | 能力 |
|------|------|
| 用户 | 微信登录、JWT 鉴权 |
| 浏览 | 分类、菜品、套餐、口味、店铺营业状态 |
| 购物车 | 加购、减购、清空、列表 |
| 订单 | 下单、支付、历史订单、订单详情、取消、再来一单 |
| 地址簿 | 地址增删改查、默认地址 |

**工程实现**

- **公共字段自动填充**：自定义 `@AutoFill` 注解 + AOP 切面，统一填充 `create_time`、`update_time`、`create_user`、`update_user`
- **登录校验**：管理端与用户端各一个 JWT 拦截器，令牌名与密钥隔离
- **来单提醒**：订单支付成功后经 WebSocket 推送至管理端，客户催单同样走该通道
- **订单超时**：定时任务每分钟扫描待付款超 15 分钟的订单并自动取消

## 快速开始

### 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+

### 数据库

创建数据库 `sky_take_out`，业务表共 11 张：

`employee`、`category`、`dish`、`dish_flavor`、`setmeal`、`setmeal_dish`、`user`、`address_book`、`shopping_cart`、`orders`、`order_detail`

> 建表脚本未随仓库提供，需按上述表结构自行初始化；表间外键关系见 `sky-pojo` 下各实体类字段。

### 配置

所有敏感配置均通过环境变量注入，仓库内不保存任何真实凭据。未设置时使用下列默认值：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `SKY_DB_HOST` | localhost | MySQL 地址 |
| `SKY_DB_PORT` | 3306 | MySQL 端口 |
| `SKY_DB_NAME` | sky_take_out | 数据库名 |
| `SKY_DB_USERNAME` | root | 数据库用户 |
| `SKY_DB_PASSWORD` | 123456 | 数据库密码 |
| `SKY_REDIS_HOST` | localhost | Redis 地址 |
| `SKY_REDIS_PORT` | 6379 | Redis 端口 |
| `SKY_REDIS_DATABASE` | 10 | Redis 库号 |
| `SKY_OSS_ENDPOINT` | oss-cn-beijing.aliyuncs.com | OSS 地域节点 |
| `SKY_OSS_ACCESS_KEY_ID` | 空 | OSS AccessKey ID |
| `SKY_OSS_ACCESS_KEY_SECRET` | 空 | OSS AccessKey Secret |
| `SKY_OSS_BUCKET_NAME` | 空 | OSS Bucket |
| `SKY_WECHAT_APPID` | 空 | 微信小程序 AppID |
| `SKY_WECHAT_SECRET` | 空 | 微信小程序 Secret |

OSS 与微信支付相关的配置留空时，文件上传与微信登录功能不可用，其余业务不受影响。

### 启动

```bash
mvn clean package -DskipTests
java -jar sky-server/target/sky-server-1.0-SNAPSHOT.jar
```

或直接在 IDE 中运行 `com.sky.SkyApplication`。

启动后接口文档地址：<http://localhost:8080/doc.html>

## 说明

本项目为 Spring Boot 学习实践项目，用于完整走通「分层架构 + 缓存 + 实时通信 + 定时任务」的工程落地，业务模型取自餐饮外卖场景，代码为个人编写实现。
