# Hệ Thống Đặt Lịch Khám Bệnh (MedBook)

Hệ thống đặt lịch khám bệnh trực tuyến được xây dựng theo kiến trúc **Microservices** hiện đại sử dụng framework **Quarkus (Java)** cho backend và HTML/JS thuần cho frontend. Hệ thống hỗ trợ đầy đủ các quy trình từ đăng ký/đăng nhập, tìm kiếm bác sĩ, đặt/hủy lịch khám kèm triệu chứng, nhắn tin trực tuyến thời gian thực đến gửi thông báo qua hàng đợi RabbitMQ.

---

## 🛠 Công Nghệ Sử Dụng

*   **Backend**: Java 17+, Quarkus 3.8.4
*   **Frontend**: HTML5, Vanilla CSS, Modern JS (ES6)
*   **Database**: MySQL 8
*   **Message Broker**: RabbitMQ (quản lý gửi email thông báo)
*   **Gateway**: Nginx & API Gateway (routing, load balancing)
*   **Containerization**: Docker & Docker Compose

---

## 📁 Cấu Trúc Dự Án

```text
Appointment-Booking-Application/
├── patient-service/        # Quản lý bệnh nhân, cấp JWT cho Patient & Admin
├── doctor-service/         # Quản lý hồ sơ bác sĩ, khóa khung giờ, đăng nhập bác sĩ
├── appointment-service/    # Tìm kiếm bác sĩ, xem slot trống, đặt lịch (kèm triệu chứng), hủy lịch
├── message-service/        # Hệ thống nhắn tin trực tuyến giữa bệnh nhân và bác sĩ
├── notification-service/   # Nhận sự kiện từ RabbitMQ để gửi email thông báo
├── api-gateway/            # Gateway reverse proxy nội bộ
├── frontend/               # Giao diện web người dùng (Nginx)
├── docker-compose.yml      # File điều phối chạy toàn bộ hệ thống bằng Docker
├── postman_test_collection.json  # Bộ kịch bản kiểm thử tự động với 25 test cases thành công
└── init-db.sql             # Script khởi tạo cơ sở dữ liệu ban đầu
```

---

## 🌐 Các Cổng Dịch Vụ Mặc Định

| Thành phần | Port | URL |
| :--- | :---: | :--- |
| **Frontend Web** | `3000` | [http://localhost:3000](http://localhost:3000) |
| **Patient Service** | `8081` | [http://localhost:8081](http://localhost:8081) |
| **Doctor Service** | `8082` | [http://localhost:8082](http://localhost:8082) |
| **Appointment Service** | `8083` | [http://localhost:8083](http://localhost:8083) |
| **Message Service** | `8084` | [http://localhost:8084](http://localhost:8084) |
| **Notification Service** | `8085` | [http://localhost:8085](http://localhost:8085) |
| **API Gateway** | `9999` | [http://localhost:9999](http://localhost:9999) |
| **RabbitMQ Management** | `15673` | [http://localhost:15673](http://localhost:15673) |
| **MySQL (Docker)** | `3308` | `localhost:3308` |

---

## 🔑 Tài Khoản Mặc Định (Hệ Thống Tự Khởi Tạo)

### Tài khoản Admin quản trị:
*   **Số điện thoại**: `1234567890`
*   **Mật khẩu**: `admin`

*(Bệnh nhân có thể đăng ký trực tiếp từ màn hình đăng ký ngoài giao diện Web).*

---

## 🚀 Hướng Dẫn Khởi Chạy

### Cách 1: Chạy Bằng Docker (Khuyến nghị)
Yêu cầu Docker Desktop đã được khởi động và chạy ổn định.

1. Mở PowerShell và thiết lập đường dẫn môi trường Java & Maven:
   ```powershell
   $env:JAVA_HOME = 'D:\Android Studio\jbr'
   $env:PATH = "$env:JAVA_HOME\bin;D:\Apache NetBeans\java\maven\bin;$env:PATH"
   ```
2. Build các module service thành file `.jar`:
   ```powershell
   mvn clean package -DskipTests
   ```
3. Chạy Docker Compose để khởi chạy toàn bộ container:
   ```powershell
   docker compose up --build -d
   ```

*Để dừng hệ thống, chạy lệnh:* `docker compose down`

---

### Cách 2: Chạy Local Không Dùng Docker (Dev Mode)
Yêu cầu MySQL đang chạy local ở cổng `3306` (thông tin kết nối mặc định: `root/89hieutk`).

Để chạy từng service độc lập, bạn mở PowerShell, thiết lập môi trường và chạy Quarkus dev mode trong thư mục của service đó:
1. Thiết lập môi trường:
   ```powershell
   $env:JAVA_HOME = 'D:\Android Studio\jbr'
   $env:PATH = "$env:JAVA_HOME\bin;D:\Apache NetBeans\java\maven\bin;$env:PATH"
   ```
2. Di chuyển vào thư mục của service và chạy lệnh (ví dụ với `patient-service`):
   ```powershell
   cd patient-service
   mvn quarkus:dev -Ddebug=false
   ```
*(Thực hiện tương tự trong các cửa sổ terminal khác cho `doctor-service`, `appointment-service`, `message-service`, `notification-service`, `api-gateway` để chạy toàn bộ hệ thống).*

---

## 📡 Danh Sách API Các Service

### 1. Patient Service (Bệnh nhân & Xác thực)
*   `POST /patients/register` - Đăng ký tài khoản bệnh nhân.
*   `POST /auth/login` - Đăng nhập tài khoản Bệnh nhân / Admin (nhận JWT Token).
*   `GET /patients/me` - Xem thông tin hồ sơ bệnh nhân đang đăng nhập.
*   `PUT /patients/me` - Cập nhật hồ sơ cá nhân (Họ tên, Email, Địa chỉ...).
*   `PUT /patients/me/password` - Đổi mật khẩu tài khoản bệnh nhân.

### 2. Doctor Service (Bác sĩ)
*   `POST /auth/login` - Đăng nhập tài khoản Bác sĩ (nhận JWT Token).
*   `GET /doctors/me` - Xem hồ sơ cá nhân bác sĩ.
*   `POST /doctors/me/block-slot` - Bác sĩ khóa một khung giờ khám.
*   `GET /doctors/me/blocked-slots` - Xem danh sách khung giờ đã khóa.
*   `DELETE /doctors/me/blocked-slots/{slotId}` - Mở khóa khung giờ khám.
*   `POST /admin/doctors` - [Admin] Tạo tài khoản bác sĩ mới.
*   `GET /admin/doctors` - [Admin] Xem toàn bộ danh sách bác sĩ.
*   `POST /admin/doctors/{id}/permission` - [Admin] Duyệt/Cấp quyền hoạt động cho bác sĩ.
*   `DELETE /admin/doctors/{id}/permission` - [Admin] Thu hồi quyền hoạt động của bác sĩ.

### 3. Appointment Service (Đặt lịch & Tra cứu)
*   `GET /appointments/doctors` - Lấy danh sách bác sĩ hợp lệ (đã duyệt hoạt động).
*   `GET /appointments/doctors/specialty/{specialty}` - Tìm kiếm bác sĩ theo chuyên khoa.
*   `GET /appointments/doctors/search?name={name}` - **[MỚI]** Tìm kiếm bác sĩ theo tên (không phân biệt hoa thường, query LIKE).
*   `GET /appointments/available/{doctorId}` - Xem các khung giờ khám còn trống của bác sĩ.
*   `POST /appointments` - Đặt lịch khám mới (hỗ trợ nhập **triệu chứng/lý do khám**).
*   `DELETE /appointments/{id}` - Bệnh nhân hủy lịch khám.
*   `DELETE /appointments/doctor/{id}` - Bác sĩ hủy lịch khám.
*   `GET /appointments/patient` - Xem danh sách lịch hẹn của bệnh nhân.
*   `GET /appointments/doctor/upcoming` - Bác sĩ xem danh sách lịch hẹn sắp tới.
*   `GET /appointments/doctor/past` - Bác sĩ xem lịch sử khám bệnh.
*   `PUT /appointments/{id}/status` - Bác sĩ cập nhật trạng thái lịch hẹn (`COMPLETED` / `NO_SHOW`).
*   `GET /appointments/upcoming-tomorrow` - Trigger lấy danh sách lịch hẹn ngày mai để gửi thông báo.

### 4. Message Service (Nhắn tin trực tuyến)
*   `POST /messages` - Gửi tin nhắn mới.
*   `GET /messages/chat?withUserId={id}` - Lấy lịch sử hội thoại với một tài khoản.
*   `GET /messages/contacts` - Lấy danh sách các liên hệ đã từng nhắn tin.

---

## 🧪 Kịch Bản Kiểm Thử Tự Động (Postman)

Hệ thống đi kèm một bộ kịch bản kiểm thử tự động toàn diện được lưu trữ tại file **[postman_test_collection.json](file:///d:/Nam3-Ky2/JavaNangCao/Appointment-Booking-Application/postman_test_collection.json)**.

### Bộ test bao gồm 25 Test Cases thành công:
1.  **Đăng ký tài khoản mới** (Tự động hóa số điện thoại động).
2.  **Đăng nhập & Quản lý phân quyền** (Patient, Admin, Doctor - tự động trích xuất và chuyển đổi Bearer Token).
3.  **Tra cứu danh sách bác sĩ hợp lệ**.
4.  **Tìm kiếm bác sĩ theo chuyên khoa**.
5.  **Tìm kiếm bác sĩ theo tên** (Chức năng tìm kiếm mới được tích hợp).
6.  **Xem khung giờ trống** (Tự động lưu trữ khung giờ trống đầu tiên để đặt lịch).
7.  **Đặt lịch khám bệnh thành công kèm theo Triệu chứng bệnh lý**.
8.  **Hủy lịch hẹn** (Bởi cả bệnh nhân và bác sĩ).
9.  **Lịch thông báo tự động** (Tích hợp sự kiện RabbitMQ & Cronjob).
10. **Nhắn tin trực tuyến thời gian thực** (Gửi, nhận tin nhắn, xem danh sách hội thoại).
11. **Quản lý hồ sơ bác sĩ** (Khóa/mở khóa khung giờ khám, cập nhật thông tin cá nhân, cấp/thu hồi quyền bởi Admin).
12. **Quản lý hồ sơ bệnh nhân** (Xem thông tin cá nhân, cập nhật địa chỉ, email và bệnh án).

*Chi tiết cách sử dụng và luồng dữ liệu tự động, vui lòng đọc thêm tại: **[Tài liệu hướng dẫn Postman Walkthrough](file:///C:/Users/ADMIN/.gemini/antigravity-ide/brain/a61e2db1-b136-44e9-8aeb-66fe4aafffd5/walkthrough.md)**.*

---

## ⚠️ Lỗi Thường Gặp & Cách Khắc Phục

### 1. Trình duyệt không tải được dữ liệu tìm kiếm hoặc đặt lịch mới:
*   **Nguyên nhân**: Do trình duyệt lưu cache file Javascript cũ (`app.js` hoặc `api.js`).
*   **Khắc phục**: Nhấn tổ hợp phím `Ctrl + F5` (hoặc `Cmd + Shift + R` trên macOS) để tải lại trang và xóa cache hoàn toàn.

### 2. Trùng lặp số điện thoại khi chạy lại Postman:
*   **Khắc phục**: Thay đổi giá trị biến `patient_phone` và `doctor_phone` trong tab **Variables** của Postman Collection, hoặc reset cơ sở dữ liệu sạch sẽ bằng lệnh:
    ```powershell
    docker compose down -v && docker compose up --build -d
    ```
