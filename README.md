# Spring Cloud 微服務範例

這是一個完整的 Spring Cloud 微服務架構範例，包含以下組件：

## 架構組件

- **服務註冊中心**: Consul
- **服務發現**: Spring Cloud Consul Discovery
- **服務通訊**: OpenFeign + LoadBalancer
- **配置管理**: Consul Key/Value
- **健康檢查**: Spring Boot Actuator + Consul
- **容錯處理**: Resilience4j
- **API 閘道器**: Spring Cloud Gateway
- **分散式追蹤**: Spring Cloud Sleuth + Zipkin

## 服務說明

### 1. Product Service (產品服務)
- **端口**: 8081
- **功能**: 管理產品資訊
- **端點**:
  - `GET /api/products/{id}` - 獲取產品詳情
  - `GET /api/products` - 獲取所有產品
  - `GET /api/products/health` - 健康檢查

### 2. Order Service (訂單服務)
- **端口**: 8082
- **功能**: 管理訂單資訊，通過 Feign 調用 Product Service
- **端點**:
  - `GET /api/orders/{id}` - 獲取訂單詳情（包含產品資訊）
  - `GET /api/orders` - 獲取所有訂單
  - `POST /api/orders` - 創建新訂單
  - `GET /api/orders/health` - 健康檢查

### 3. API Gateway (API 閘道器)
- **端口**: 8080
- **功能**: 統一 API 入口，路由到各個微服務
- **路由規則**:
  - `/api/products/**` → Product Service
  - `/api/orders/**` → Order Service
  - `/products/**` → Product Service (直接路由)
  - `/orders/**` → Order Service (直接路由)

## 快速啟動

### 方法一：使用啟動腳本
```bash
# Windows
start-services.bat

# 或手動執行以下步驟
```

### 方法二：手動啟動

1. **啟動基礎設施**
```bash
docker-compose up -d
```

2. **啟動 Product Service**
```bash
cd product-service
mvn spring-boot:run
```

3. **啟動 Order Service**
```bash
cd order-service
mvn spring-boot:run
```

4. **啟動 API Gateway**
```bash
cd api-gateway
mvn spring-boot:run
```

## 測試端點

### 通過 API Gateway 測試
```bash
# 獲取產品資訊
curl http://localhost:8080/api/products/1

# 獲取訂單資訊（包含產品詳情）
curl http://localhost:8080/api/orders/1

# 創建新訂單
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 2}'
```

### 直接訪問服務
```bash
# 直接訪問 Product Service
curl http://localhost:8081/api/products/1

# 直接訪問 Order Service
curl http://localhost:8082/api/orders/1
```

## 監控和追蹤

### Consul UI
- **URL**: http://localhost:8501
- **功能**: 查看服務註冊狀態、健康檢查

### Zipkin UI
- **URL**: http://localhost:9411
- **功能**: 分散式追蹤、請求鏈路分析

### Actuator 端點
- **Product Service**: http://localhost:8081/actuator
- **Order Service**: http://localhost:8082/actuator
- **API Gateway**: http://localhost:8080/actuator

## 容錯測試

### 測試 Circuit Breaker
```bash
# 訪問會觸發錯誤的產品 ID
curl http://localhost:8080/api/products/999
```

### 測試服務降級
當 Product Service 不可用時，Order Service 會返回降級響應。

## 配置說明

### Resilience4j 配置
- **Circuit Breaker**: 失敗率閾值 50%，等待時間 30 秒
- **Retry**: 最大重試 3 次，等待時間 1 秒
- **Time Limiter**: 超時時間 3 秒

### 分散式追蹤
- **採樣率**: 100%
- **追蹤系統**: Zipkin

## 專案結構
```
consul/
├── docker-compose.yml          # 基礎設施配置
├── start-services.bat          # 啟動腳本
├── README.md                   # 說明文檔
├── product-service/            # 產品服務
│   ├── pom.xml
│   └── src/main/java/...
├── order-service/              # 訂單服務
│   ├── pom.xml
│   └── src/main/java/...
└── api-gateway/                # API 閘道器
    ├── pom.xml
    └── src/main/java/...
```

## 技術棧
- **Spring Boot**: 3.5.6
- **Spring Cloud**: 2025.0.0
- **Java**: 17
- **Consul**: 1.15
- **Zipkin**: Latest
- **Resilience4j**: 2.1.0
