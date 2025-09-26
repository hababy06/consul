@echo off
echo Starting Spring Cloud Microservices Demo...

echo.
echo 1. Starting Consul and Zipkin...
docker-compose up -d

echo.
echo 2. Waiting for Consul to start...
timeout /t 10 /nobreak

echo.
echo 3. Starting Product Service...
start "Product Service" cmd /k "cd product-service && mvn spring-boot:run"

echo.
echo 4. Waiting for Product Service to start...
timeout /t 15 /nobreak

echo.
echo 5. Starting Order Service...
start "Order Service" cmd /k "cd order-service && mvn spring-boot:run"

echo.
echo 6. Waiting for Order Service to start...
timeout /t 15 /nobreak

echo.
echo 7. Starting API Gateway...
start "API Gateway" cmd /k "cd api-gateway && mvn spring-boot:run"

echo.
echo All services are starting...
echo.
echo Services URLs:
echo - Consul UI: http://localhost:8500
echo - Zipkin UI: http://localhost:9411
echo - API Gateway: http://localhost:8080
echo - Product Service: http://localhost:8081
echo - Order Service: http://localhost:8082
echo.
echo Test endpoints:
echo - GET http://localhost:8080/api/products/1
echo - GET http://localhost:8080/api/orders/1
echo - GET http://localhost:8080/products/1
echo - GET http://localhost:8080/orders/1
echo.
pause
