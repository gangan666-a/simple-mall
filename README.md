# 简易商城 simple-mall（含DB）

基于 Spring Boot 的「商品浏览 → 下单 → 模拟支付」演示项目，含完整 MySQL 数据库（建表 + 种子数据）。

- **技术栈**：Spring Boot 3.5.16 · Spring MVC + Thymeleaf · Spring Data JPA · MySQL 8.4 · Java 25
- **数据库**：外部 MySQL 8.4.5（安装在 `D:\MySQL\mysql-8.4.5-winx64`，库 `shopdb`，用户 `shop` / 密码 `shop123456`；首次启动自动建表并写入 8 个演示商品）

## 如何运行

依赖软件（均已装好）：
- **JDK 25**：`D:\jdk25\jdk-25.0.2`（`JAVA_HOME` 已指向它）
- **MySQL 8.4.5**：`D:\MySQL\mysql-8.4.5-winx64`（库 `shopdb`，用户 `shop`）
- **DBeaver Community**：`D:\DBeaver\dbeaver\dbeaver.exe`（已预置 shopdb 连接）

```bash
# 方式一：一键启动（自动启动 MySQL + 应用）
双击 run.cmd

# 方式二：手动
D:\MySQL\start-mysql.cmd            # 先启动 MySQL（如未运行）
cd d:/work/0802/0802-2
./mvnw clean package
java -jar target/simple-mall-0.0.1-SNAPSHOT.jar
```

启动后访问 **http://localhost:8080** 。

## 页面与功能

| 路由 | 说明 |
| --- | --- |
| `/` 或 `/products` | 商品列表 |
| `/product/{id}` | 商品详情（选数量 → 立即购买） |
| `/order/confirm?productId=&quantity=` | 确认订单（填写收货人/手机号/地址） |
| `POST /order` | 提交订单（校验并扣减库存） |
| `/order/{orderNo}` | 订单详情（待支付可去支付 / 取消） |
| `/order/{orderNo}/pay` | 模拟收银台：支付宝 / 微信支付 → **扫码支付**；银行卡 → **先选银行并绑定卡号，再输入支付密码** |
| `/order/{orderNo}/pay/success` | 支付成功页 |
| `/orders` | 我的订单（可继续支付 / 取消） |

> 查看数据库表：打开 **DBeaver**，双击左侧「shopdb（本地 MySQL）」连接即可浏览 `product` / `shop_order` / `order_item` 三张表。

## 关键设计

- **下单**：`ShopService.createOrder` 在单事务内完成「校验库存 → 扣减库存 → 生成订单 + 明细快照」，失败整体回滚。
- **模拟支付**：`payOrder` 校验订单为待支付后置为已支付，记录支付方式、支付时间；支付宝/微信为扫码（页面内 SVG 二维码），银行卡需绑定发卡银行与卡号（服务端仅保存**卡号尾号 4 位**，不保存完整卡号）。
- **取消订单**：仅待支付订单可取消，并自动回补库存。
- **金额**：`BigDecimal`（12 位精度、2 位小数），避免浮点误差。
- **错误处理**：`GlobalExceptionHandler` 把业务异常（如库存不足）渲染到 `error.html`。
