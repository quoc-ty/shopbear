# Báo cáo cải tạo cấu trúc ShopBear

## 1. Mục tiêu

Repo được tổ chức theo hướng **monorepo**: frontend, các backend service và cấu hình hạ tầng cùng nằm trong một Git repository, nhưng mỗi phần có thư mục và vòng đời build riêng. Hiện tại frontend đã có scaffold React/Vite; trong backend chỉ `user-service` có ứng dụng chạy được.

## 2. Những thay đổi đã thực hiện

- Chuyển ứng dụng Spring Boot, Maven project, source, resource và test cũ vào `services/user-service/`.
- Đổi tên ứng dụng thành `user-service`, mặc định chạy cổng `8081`.
- Giữ nguyên package và API auth hiện có để không đổi các endpoint FE có thể đang tích hợp.
- Giữ identity, credential, auth session và customer profile trong cùng service. Đăng ký hiện ghi các dữ liệu này trong cùng transaction, nên tách chúng lúc này sẽ tạo phụ thuộc liên service chưa cần thiết.
- Đưa cấu hình database và JWT sang biến môi trường; thêm endpoint health/info qua Actuator.
- Thêm Dockerfile cho `user-service` và Docker Compose để chạy service với một PostgreSQL riêng.
- Tạo thư mục hướng dẫn cho `catalog-service`, `fulfillment-service` và `commerce-service`; đây vẫn là placeholder, chưa có code nghiệp vụ hay API.
- Khởi tạo frontend bằng React 19, Vite 8 và JavaScript; có cấu hình ESLint và các lệnh dev/build/lint/preview riêng.
- Thêm README ở root mô tả cấu trúc và cách chạy.

## 3. Cấu trúc repo

```text
shopbear/
├── services/
│   ├── user-service/        # Spring Boot: identity, auth, customer profile
│   ├── catalog-service/     # kế hoạch: nhà hàng, menu, danh mục
│   ├── fulfillment-service/ # kế hoạch: xử lý giao nhận
│   └── commerce-service/    # kế hoạch: giỏ hàng, giá, checkout, thanh toán
├── frontend/                # ứng dụng React/Vite (độc lập)
│   ├── public/               # tài nguyên tĩnh được phục vụ nguyên trạng
│   ├── src/
│   │   ├── components/       # UI tái sử dụng, hiện có SiteHeader
│   │   ├── hooks/            # React hooks, hiện có useDocumentTitle
│   │   ├── pages/            # màn hình cấp trang, hiện có HomePage
│   │   ├── services/         # tích hợp API, hiện có API base URL
│   │   ├── styles/           # reset, tokens, style toàn cục/trang
│   │   ├── assets/           # ảnh/font import qua mã nguồn
│   │   ├── App.jsx           # component gốc chọn trang
│   │   └── main.jsx          # điểm khởi chạy React
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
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
| Frontend | Giao diện khách hàng/nhân viên theo phạm vi sản phẩm | Đã có scaffold React/Vite; UI và tích hợp nghiệp vụ chưa triển khai |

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

## 7. Frontend

Frontend là ứng dụng độc lập tại `frontend/`, dùng React 19, Vite 8 và JavaScript ES modules. `frontend/vite.config.js` hiện chỉ bật React plugin và Vite DevTools trong chế độ dev; chưa cấu hình proxy API, router, thư viện UI hay quản lý trạng thái. `index.html` là HTML shell chứa metadata và mount point; nội dung giao diện được React mount từ `src/main.jsx`, còn `App.jsx` chọn `HomePage` làm trang hiện tại.

### Cấu trúc source hiện tại

```text
frontend/
├── public/                  # tài nguyên tĩnh
├── src/
│   ├── assets/              # ảnh và tài nguyên được import
│   ├── components/          # thành phần giao diện tái sử dụng
│   │   └── SiteHeader.jsx   # header/wordmark ShopBear
│   ├── hooks/               # hook dùng lại
│   │   └── useDocumentTitle.js
│   ├── pages/               # màn hình cấp trang
│   │   └── HomePage.jsx     # trang chủ
│   ├── services/            # cấu hình/tích hợp dịch vụ
│   │   └── api.js           # API base URL
│   ├── styles/
│   │   ├── reset.css        # reset mặc định trình duyệt
│   │   ├── variables.css    # design tokens/CSS custom properties
│   │   ├── global.css       # style toàn cục
│   │   └── home-page.css    # style trang chủ
│   ├── App.jsx              # component gốc, gắn trang hiện tại
│   └── main.jsx             # mount React vào #root, nạp CSS
├── index.html               # HTML entry
├── package.json             # scripts và dependencies của FE
└── vite.config.js           # cấu hình Vite
```

Trang chủ hiện hiển thị chữ ShopBear màu nâu ở góc trên trái, không có nền riêng. `index.html` không còn giao diện mẫu Vite. Khi thêm tính năng, tiếp tục tách theo phạm vi nghiệp vụ để tránh dồn UI vào `App.jsx`; có thể mở rộng bằng các module sau:

```text
src/
├── features/                # module nghiệp vụ khi tính năng được triển khai
│   ├── auth/                # đăng nhập, đăng ký, phiên người dùng
│   ├── catalog/             # nhà hàng, danh mục, món ăn
│   ├── cart/                # giỏ hàng và tính tạm tính
│   └── orders/              # checkout và theo dõi đơn
└── shared/                  # mã dùng chung khi có nhu cầu thực tế
```

Mỗi feature nên giữ gần nhau màn hình, component, gọi API và kiểu dữ liệu của chính feature đó; chỉ đưa mã dùng chung thực sự vào `shared/`. Không để frontend gọi hostname nội bộ của container. Trong local, API auth hiện nghe tại `http://localhost:8081`; base URL mặc định đặt trong `src/services/api.js` và có thể ghi đè bằng `VITE_API_BASE_URL`. Khi thêm nhiều backend, nên đưa gateway/reverse proxy làm entry point. Không đặt secret phía server trong biến `VITE_*`, vì các giá trị này được đóng gói và hiển thị ở trình duyệt.

### Chạy frontend

```powershell
cd frontend
npm install
npm run dev
```

Các lệnh khác: `npm run build`, `npm run lint`, `npm run preview`. Đây là package riêng, chạy song song với backend; Vite mặc định phục vụ frontend ở `http://localhost:5173`. Đã có API base URL mặc định tại `src/services/api.js` và có thể ghi đè qua `VITE_API_BASE_URL`; chưa có proxy API hoặc lời gọi endpoint nghiệp vụ.

## 8. API hiện có

Các endpoint auth được giữ nguyên:

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`

FE hiện có thể gọi trực tiếp `http://localhost:8081` khi phát triển local. Chưa có gateway và chưa có base URL thống nhất cho môi trường production; nên cấu hình FE thông qua một API base URL và đặt gateway/reverse proxy trước các service khi các service khác được triển khai.

## 9. Cách phát triển service mới

1. Tạo ứng dụng build độc lập trong thư mục service tương ứng, với port và cấu hình riêng.
2. Xác định dữ liệu nào service đó sở hữu; không dùng chung schema/database nội bộ với service khác.
3. Viết API contract trước khi FE hoặc service khác phụ thuộc vào API đó.
4. Bổ sung service và database riêng vào Compose để chạy local; không buộc FE biết hostname nội bộ của service.
5. Thêm workflow CI để build/test phần bị ảnh hưởng; bổ sung đóng gói và triển khai khi đã chọn môi trường deploy.

## 10. Giới hạn hiện tại và bước tiếp theo

- Đây là monorepo được chuẩn bị cho microservice, chưa phải hệ thống gồm nhiều service độc lập đang hoạt động.
- Chưa có gateway, service discovery, message broker, CI/CD workflow, UI nghiệp vụ frontend hay service catalog/commerce/fulfillment.
- Test cũ được chuyển cùng `user-service`; trong lần cải tạo này chưa chạy build/test.
- Nên tiếp theo chốt API contract, cấu hình API base URL cho FE, thêm database migrations, rồi triển khai một domain service tại một thời điểm. Đặt gateway trước FE khi có từ hai backend API trở lên.
