# Xin Yu Mall

Xin Yu Mall 是一个基于 Spring Boot 的电商后端项目，覆盖用户、商品、分类、购物车、收货地址、订单、支付回调、库存扣减与 AI 对话等业务模块。项目重点不只是 CRUD，而是围绕下单链路做了 Redis 预扣库存、RocketMQ 异步落库、事务消息、分布式锁、定时补偿和缓存重建等工程化处理。

## 技术栈

- Java 21
- Spring Boot 3.5.12
- Spring Web / Validation / WebFlux
- Spring Cloud OpenFeign
- MyBatis-Plus 3.5.7
- MySQL
- Redis
- Redisson
- RocketMQ
- Caffeine Cache
- JWT
- SpringDoc OpenAPI
- Lombok

## 功能模块

- 用户端
  - 登录、注册、验证码、个人信息、密码修改、注销
  - 商品列表、商品详情、分类查询
  - 购物车增删改查、数量调整、汇总
  - 收货地址管理、默认地址选择
  - 订单确认、创建、列表、详情、取消
  - 模拟支付、支付回调
  - AI 会话创建、历史记录、流式对话

- 管理端(待完善)
  - 管理员登录
  - 商品新增、编辑、上下架、删除、分页查询
  - 分类列表、分类树、新增、编辑、启停、删除
  - 收货地址查询

- 后台任务与异步链路
  - 订单超时取消
  - 支付重复退款补偿
  - 库存扣减失败重试
  - 库存释放失败重试
  - 库存日志清理
  - Redis 库存校验与重建
  - 商品、分类缓存更新消费

## 核心业务链路

### 下单与扣库存

下单链路的核心目标是防止超卖，并保证 Redis 库存、MySQL 订单数据和异步库存任务之间尽量一致。

1. 用户提交购物车商品和收货地址。
2. 服务通过 Redisson 对订单号加锁，防止重复下单。
3. 校验购物车、商品状态、收货地址归属和订单金额。
4. 使用 Redis Lua 脚本一次性检查并预扣多个商品库存。
5. 使用 RocketMQ 事务消息提交本地事务：
   - 写入订单主表
   - 写入订单明细
   - 写入库存扣减日志
   - 写入商品库存流水
   - 清理购物车
6. 本地事务提交后，RocketMQ 消费端异步扣减数据库库存。
7. 若异步扣减失败，定时任务会扫描未完成日志并重新投递扣减消息。

### 取消订单与释放库存

1. 用户或系统触发订单取消。
2. 服务对订单号加分布式锁，避免重复取消。
3. 校验订单状态，只有待支付订单可以取消。
4. 写入库存释放日志和商品库存流水。
5. 回补 Redis 库存。
6. 发送 RocketMQ 消息，异步释放数据库库存。
7. 定时任务兜底重试未完成的库存释放任务。

### 缓存与库存重建

- 启动时会通过 `ProductWarmUpRunner` 将商品 ID 写入布隆过滤器，并预热商品库存到 Redis。
- 商品库存缺失时会触发库存重建。
- 库存重建通过数据库库存和未完成库存流水计算快照，降低 Redis 缓存丢失后的不一致风险。
- 商品、分类相关缓存更新通过 RocketMQ 消费端异步处理。

## 项目结构

```text
src/main/java/com/wcw/xinyumall
├── client              # AI 服务调用客户端
├── common              # 通用结果、异常、枚举、工具、MQ 消费者、定时任务
├── conf                # Spring、Redis、MyBatis-Plus、缓存等配置
├── controller          # app 与 admin 接口
├── dto                 # 内部传输对象
├── entity              # 数据库实体
├── interceptor         # 登录拦截器
├── mapper              # MyBatis-Plus Mapper
├── properties          # 配置属性
├── service             # 业务接口
├── service/impl        # 业务实现
├── vo                  # 请求与响应对象
└── warm                # 启动预热逻辑
```

## 环境要求

本地运行前需要准备：

- JDK 21
- Maven 3.9+
- MySQL 8.x
- Redis
- RocketMQ NameServer 和 Broker
- 可选：AI 服务，默认地址为 `http://localhost:8000`

项目当前没有内置 SQL 初始化脚本和 Docker Compose，数据库表结构需要根据 `entity` 包中的实体类自行创建或通过已有环境导入。

## 配置说明

项目会在启动时读取根目录 `.env` 文件，并将其中的变量注入为系统属性。可以从示例文件复制一份, 将变量值替换为实际值。

主要配置项：

```env
MYSQL_URL=jdbc:mysql://127.0.0.1:3306/xinyumall?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
MYSQL_USERNAME=root
MYSQL_PASSWORD=your_mysql_password

REDIS_HOST=127.0.0.1
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password
REDIS_DATABASE=0

ROCKETMQ_NAME_SERVER=127.0.0.1:9876
ROCKETMQ_PRODUCER_GROUP=default-producer-group
ROCKETMQ_SEND_MESSAGE_TIMEOUT=3000
ROCKETMQ_PULL_BATCH_SIZE=10

SERVER_PORT=8090
SERVER_ADDRESS=127.0.0.1

JWT_SECRET=replace_me_with_at_least_32_bytes
JWT_EXPIRATION=21600000
```

`application.yaml` 中还有默认配置，未设置环境变量时会使用默认值。

## 启动项目

编译检查：

```bash
mvn clean test -DskipTests
```

启动服务：

```bash
mvn spring-boot:run
```

默认访问地址：

```text
http://127.0.0.1:8090
```

SpringDoc 页面：

```text
http://127.0.0.1:8090/swagger-ui/index.html
```

注意：`mvn test` 会启动完整 Spring 上下文。如果本地没有 Redis、MySQL、RocketMQ 等依赖服务，测试可能因为环境连接失败而失败。仅验证代码能否编译时，可以优先使用 `mvn clean test -DskipTests`。

## 常用接口入口

用户端接口：

- `/app/user`
- `/app/category`
- `/app/product`
- `/app/shoppingCart`
- `/app/receiver`
- `/app/order`
- `/app/payOrder`
- `/app/agent`

管理端接口：

- `/admin/user`
- `/admin/category`
- `/admin/product`
- `/admin/receiver`

认证方式：

- 登录成功后返回 JWT。
- 请求需要认证的接口时，在 Header 中携带：

```text
Authorization: Bearer <token>
```

## RocketMQ 主题与消费组

主要主题：

- `inventory-topic`：库存扣减、库存释放
- `order-topic`：订单超时取消、模拟支付
- `product-topic`：商品缓存更新
- `category-topic`：分类缓存更新

主要消费逻辑位于：

- `common/consumer/StockDeductConsumer.java`
- `common/consumer/StockReleaseConsumer.java`
- `common/consumer/ExpireCancelConsumer.java`
- `common/consumer/MockPayConsumer.java`
- `common/consumer/ProductCacheUpdateConsumer.java`
- `common/consumer/*Category*Consumer.java`

## 定时任务

主要定时任务位于 `common/scheduledTask`：

- `ExpireCancelTask`：扫描并取消超时订单
- `PayRepeatRefundTask`：处理重复支付退款补偿
- `RedisStockCheckTask`：定期校验和重建 Redis 库存
- `StockDeductTask`：库存扣减消息重试、失败处理、长期日志处理
- `StockReleaseTask`：库存释放消息重试、失败处理、长期日志处理
- `StockLogClearTask`：库存日志清理

## 本地开发建议

- 修改订单、库存、支付链路后，优先执行 `mvn clean test -DskipTests` 做快速编译验证。
- 如果要执行完整测试，请先确认 MySQL、Redis、RocketMQ 均已启动且 `.env` 配置正确。
- 订单与库存链路依赖 Redis Lua、RocketMQ 事务消息和定时补偿，改动时建议按“Redis 预扣 -> 本地事务 -> MQ 消费 -> 定时补偿”完整链路验证。
- 当前仓库没有数据库初始化脚本，首次部署时需要补齐建表脚本或从已有数据库导出结构。

