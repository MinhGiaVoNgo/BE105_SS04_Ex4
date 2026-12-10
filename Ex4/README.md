# Bài tập 4: Cân bằng tải phía Client với `@LoadBalanced`

## Điểm nổi bật
- `product-service`:
  - `spring.application.name=ProductService`
  - `server.port=${PORT:8082}` — linh hoạt đổi port qua biến môi trường hoặc `--server.port=8084`.
  - `eureka.instance.instance-id=${spring.application.name}:${server.port}:${random.value}` — đảm bảo nhiều instance chạy trên cùng máy đăng ký riêng biệt trên Eureka.
  - `ProductController` ghi log kèm số port của instance xử lý request (`[ProductService - port 8082]` / `[ProductService - port 8084]`).
- `order-service`:
  - Cấu hình Bean `@LoadBalanced` cho `RestTemplate` trong `RestTemplateConfig`.
  - Gọi trực tiếp `http://ProductService/api/v1/products/{id}` mà không cần biết port.

## Cách chạy 2 instance Product-Service & kiểm thử Load Balancing

### 1. Chạy Eureka Server (Ex1)
```bash
cd M:\JAVA_BACKEND\BTVN_Devops\SS04\Ex1\discovery-server
mvn spring-boot:run
```

### 2. Chạy 2 instance `product-service` (port 8082 và 8084)
- **Trong IntelliJ IDEA:**
  1. Chạy `ProductServiceApplication` bình thường -> Instance 1 chạy ở port `8082`.
  2. Click tên cấu hình -> **Edit Configurations...** -> **Modify options** -> tích **Allow multiple instances**.
  3. Điền **Program arguments**: `--server.port=8084` -> **Apply** -> **OK** -> bấm **Run** lần nữa -> Instance 2 chạy ở port `8084`.
- **Hoặc bằng Maven CLI (2 terminal):**
  ```bash
  # Terminal 1 (port 8082)
  cd M:\JAVA_BACKEND\BTVN_Devops\SS04\Ex4\product-service
  mvn spring-boot:run

  # Terminal 2 (port 8084)
  cd M:\JAVA_BACKEND\BTVN_Devops\SS04\Ex4\product-service
  mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8084"
  ```
Kiểm tra trên http://localhost:8761 sẽ thấy `PRODUCTSERVICE` có **2 instances** `UP` (8082 và 8084).

### 3. Chạy `order-service` (port 8083) và gửi nhiều request tạo đơn hàng
```bash
cd M:\JAVA_BACKEND\BTVN_Devops\SS04\Ex4\order-service
mvn spring-boot:run
```
Gọi `POST http://localhost:8083/api/v1/orders` nhiều lần liên tiếp:
```bash
curl -X POST http://localhost:8083/api/v1/orders ^
  -H "Content-Type: application/json" ^
  -d "{\"customerId\":1,\"productId\":1,\"quantity\":2}"
```
Quan sát log của 2 instance `product-service`: request được chia đều (Round-Robin) giữa port `8082` và port `8084`.
