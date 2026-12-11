# Báo cáo cải tạo cấu trúc ShopBear

## 1. Mục tiêu

Repo được tổ chức theo hướng **monorepo**: frontend, các backend service và cấu hình hạ tầng cùng nằm trong một Git repository, nhưng mỗi service có thư mục và vòng đời build riêng. Đây là bước chuẩn bị để phát triển theo microservice; hiện tại chỉ `user-service` có ứng dụng chạy được.

## 2. Những thay đổi đã thực hiện

- Chuyển ứng dụng Spring Boot, Maven project, source, resource và test cũ vào `services/user-service/`.
- Đổi tên ứng dụng thành `user-service`, mặc định chạy cổng `8081`.
- Giữ nguyên package và API auth hiện có để không đổi các endpoint FE có thể đang tích hợp.
- Giữ identity, credential, auth session và customer profile trong cùng service. Đăng ký hiện ghi các dữ liệu này trong cùng transaction, nên tách chúng lúc này sẽ tạo phụ thuộc liên service chưa cần thiết.
- Đưa cấu hình database và JWT sang biến môi trường; thêm endpoint health/info qua Actuator.
- Thêm Dockerfile cho `user-service` và Docker Compose để chạy service với một PostgreSQL riêng.
- Tạo thư mục hướng dẫn cho `catalog-service`, `fulfillment-service`, `commerce-service` và `frontend`. Đây mới là placeholder, chưa có code nghiệp vụ hay API.
- Thêm README ở root mô tả cấu trúc và cách chạy.

## 3. Cấu trúc repo

```text
shopbear/
├── services/
│   ├── user-service/        # Spring Boot: identity, auth, customer profile
│   ├── catalog-service/     # kế hoạch: nhà hàng, menu, danh mục
│   ├── fulfillment-service/ # kế hoạch: xử lý giao nhận
│   └── commerce-service/    # kế hoạch: giỏ hàng, giá, checkout, thanh toán
├── frontend/                # chỗ đặt ứng dụng FE
├── infrastructure/
│   ├── docker-compose.yml
│   └── .env.example
├── document/
└── README.md
```

Maven Wrapper (`mvnw`, `mvnw.cmd`) hiện vẫn ở root để dùng chung; đường dẫn pom của service được truyền rõ trong lệnh build.

## 4. Ranh giới domain dự kiến

| Thành phần | Trách nhiệm dự kiến | Trạng thái |
|---|---|---|
| User | Tài khoản, thông tin xác thực, phiên đăng nhập, JWT, customer profile cơ bản | Có code auth hiện tại |
| Catalog | Nhà hàng, menu, món ăn, trạng thái hiển thị/khả dụng | Chỉ có README |
| Commerce | Giỏ hàng, tính giá, checkout, đơn mua và vòng đời thanh toán | Chỉ có README |
| Fulfillment | Chuẩn bị đơn, phân công tài xế, trạng thái giao hàng | Chỉ có README |
| Frontend | Giao diện khách hàng/nhân viên theo phạm vi sản phẩm | Chỉ có README |

Mỗi service khi được triển khai cần sở hữu dữ liệu của mình. Không cho service khác truy cập trực tiếp database hoặc entity nội bộ. Các trao đổi sẽ đi qua API hoặc sự kiện được định nghĩa rõ. Khi có nhiều API, thêm gateway/reverse proxy làm địa chỉ đầu vào ổn định cho FE; gateway chưa được tạo trong bước này.

## 5. Cấu hình local

Yêu cầu: Java 21 và Docker Compose. Từ thư mục root:

1. Tạo file cấu hình local:

   ```powershell
   Copy-Item infrastructure/.env.example .env
   ```

2. Mở `.env`, đặt `SHOPBEAR_JWT_SECRET` thành secret ngẫu nhiên mạnh (ít nhất 32 bytes). Ví dụ có OpenSSL:

   ```sh
   openssl rand -base64 48
   ```

   Không commit `.env` hoặc dùng secret này ở môi trường production. Compose chủ động dừng nếu biến JWT secret chưa được đặt.

3. Chạy service và database:

   ```sh
   docker compose -f infrastructure/docker-compose.yml up --build
   ```

4. Địa chỉ local:

   - User service: `http://localhost:8081`
   - PostgreSQL từ máy host: `localhost:5433`
   - PostgreSQL từ container user service: `user-db:5432`

Dừng bằng `Ctrl+C`; để xóa container nhưng giữ data volume, chạy `docker compose -f infrastructure/docker-compose.yml down`. Chỉ khi muốn xóa cả dữ liệu database local mới dùng thêm `-v`.

Build trực tiếp bằng Maven Wrapper:

```powershell
./mvnw.cmd -f services/user-service/pom.xml clean package
```

Trên macOS/Linux dùng `./mvnw` thay cho `./mvnw.cmd`.

## 6. Biến môi trường user service

| Biến | Ý nghĩa | Mặc định |
|---|---|---|
| `SERVER_PORT` | Cổng HTTP | `8081` |
| `SPRING_DATASOURCE_URL` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5432/shopbear_user` |
| `SPRING_DATASOURCE_USERNAME` | Tên đăng nhập DB | `shopbear` |
| `SPRING_DATASOURCE_PASSWORD` | Mật khẩu DB | `shopbear` |
| `SHOPBEAR_JWT_SECRET` | Khóa ký JWT; bắt buộc | Không có |
| `SHOPBEAR_AUTH_INACTIVITY_TIMEOUT` | Timeout không hoạt động của phiên | `30d` |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | Cách Hibernate cập nhật schema | `update` |
| `SPRING_JPA_SHOW_SQL` | In SQL ra log | `false` |

Credential DB mặc định trong Compose chỉ dành cho local. Schema đang dùng Hibernate `update`; trước khi triển khai môi trường có dữ liệu cần thay bằng migration có phiên bản, ví dụ Flyway hoặc Liquibase.

## 7. API hiện có

Các endpoint auth được giữ nguyên:

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`

FE hiện có thể gọi trực tiếp `http://localhost:8081` khi phát triển local. Chưa có gateway và chưa có base URL thống nhất cho môi trường production; nên cấu hình FE thông qua một API base URL và đặt gateway/reverse proxy trước các service khi các service khác được triển khai.

## 8. Cách phát triển service mới

1. Tạo ứng dụng build độc lập trong thư mục service tương ứng, với port và cấu hình riêng.
2. Xác định dữ liệu nào service đó sở hữu; không dùng chung schema/database nội bộ với service khác.
3. Viết API contract trước khi FE hoặc service khác phụ thuộc vào API đó.
4. Bổ sung service và database riêng vào Compose để chạy local; không buộc FE biết hostname nội bộ của service.
5. Thêm workflow CI để build/test phần bị ảnh hưởng; bổ sung đóng gói và triển khai khi đã chọn môi trường deploy.

## 9. Giới hạn hiện tại và bước tiếp theo

- Đây là monorepo được chuẩn bị cho microservice, chưa phải hệ thống gồm nhiều service độc lập đang hoạt động.
- Chưa có gateway, service discovery, message broker, CI/CD workflow, frontend scaffold hay service nghiệp vụ catalog/commerce/fulfillment.
- Test cũ được chuyển cùng `user-service`; trong lần cải tạo này chưa chạy build/test.
- Nên tiếp theo chốt API contract và FE framework, thêm database migrations, rồi triển khai một domain service tại một thời điểm. Đặt gateway trước FE khi có từ hai backend API trở lên.
