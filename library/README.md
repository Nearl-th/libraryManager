# 图书馆管理系统（微服务版）

> 模块：API Gateway + Auth + Book + Loan（借阅）  
> 支持：图书增删改查、借阅/归还、统一网关入口、JWT鉴权、服务注册发现(Nacos)、Feign调用、Resilience4j熔断、RabbitMQ事件（可选）

## 1. 启动方式（Docker Compose 推荐）

```bash
# 在项目根目录
docker-compose up -d --build

# 查看容器
docker-compose ps
```

- Nacos 控制台: http://localhost:8848/nacos  (默认 nacos/nacos)
- RabbitMQ 控制台: http://localhost:15672  (admin/admin123)

## 2. 关键接口（通过网关 8080）

### 2.1 注册/登录获取 JWT
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password123"}'

curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password123"}'
```

把返回的 token 记录下来，例如：
TOKEN=eyJhbGciOi...

### 2.2 图书 CRUD
```bash
# 新增图书
curl -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"isbn":"9787300000000","title":"Spring Cloud 实战","author":"张三","publisher":"XX出版社","category":"技术","stock":5}'

# 查询列表（分页 + 模糊搜索 q）
curl "http://localhost:8080/api/v1/books?page=0&size=10&q=spring" \
  -H "Authorization: Bearer $TOKEN"

# 查询详情
curl http://localhost:8080/api/v1/books/1 \
  -H "Authorization: Bearer $TOKEN"

# 更新
curl -X PUT http://localhost:8080/api/v1/books/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"stock":10}'

# 删除
curl -X DELETE http://localhost:8080/api/v1/books/1 \
  -H "Authorization: Bearer $TOKEN"
```

### 2.3 借阅/归还
```bash
# 借阅
curl -X POST http://localhost:8080/api/v1/loans \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"userId":1,"bookId":1,"dueAt":"2026-01-31T00:00:00Z"}'

# 归还
curl -X POST http://localhost:8080/api/v1/loans/1/return \
  -H "Authorization: Bearer $TOKEN"
```

## 3. 本地运行（不使用 Docker）

1) 启动 MySQL、Nacos、RabbitMQ（可选）  
2) 分别进入各模块运行：
```bash
mvn -q -DskipTests clean package
# 再分别：mvn spring-boot:run
```

## 4. 说明

- `common` 模块提供统一响应 `ApiResponse` 与统一异常处理 `GlobalExceptionHandler`
- `api-gateway` 在网关层校验 JWT，并把用户名注入 `X-User-Name` 头转发给下游服务
- `loan-service` 通过 Feign 调用 `book-service` 的库存接口（扣减/归还时加回）
