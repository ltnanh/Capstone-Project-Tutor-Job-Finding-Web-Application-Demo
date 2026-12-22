# Tutor Job Finding Web Application — Local Demo (Group 11)

Ứng dụng web demo chạy **local** triển khai đầy đủ kiến trúc **MVC (React + Vite Client / Java 21 Spring Boot Server / 14 bảng H2 Relational DB)** và toàn bộ **21 Use Case** đã đặc tả trong báo cáo `System_Analysis_Group11.pdf`.

---

## 1. Kiến trúc, Công nghệ & Cơ chế giao tiếp

### 1.1. Các thành phần trong bản Demo chạy bằng gì?

| Thành phần | Thư mục | Công nghệ / Framework sử dụng | Vai trò & Cổng chạy |
| :--- | :--- | :--- | :--- |
| **Frontend (Client)** | `client/` | **React 18**, **Vite 5**, CSS thuần, **Browser Fetch API** (`src/api.js`) | Render giao diện SPA tiếng Việt (22 màn hình), lưu JWT trong `localStorage`, chạy trên **Node.js** tại `http://localhost:5173` |
| **Backend (Server)** | `server/` | **Java 21 (OpenJDK)**, **Spring Boot 3.4.2**, **Spring Web MVC** (Embedded **Apache Tomcat 10.1**), **Spring Security 6**, **JJWT 0.12.6**, **BCrypt** | Xử lý REST API, xác thực JWT, phân quyền RBAC 4 vai trò (`Student`, `Parent`, `Tutor`, `Administrator`), logic ví `@Transactional`, chạy tại `http://localhost:8080` |
| **ORM & Data Access** | `server/` | **Spring Data JPA**, **Hibernate ORM 6.6**, **HikariCP** | Ánh xạ 14 lớp Entity (`model/`) sang 14 bảng quan hệ và thực thi giao dịch ACID |
| **Database** | `server/data/` | **H2 Database 2.3** (lưu file local `tutordb.mv.db`, bật `MODE=PostgreSQL`) | Lưu trữ bền vững 14 bảng dữ liệu theo đúng ERD; có giao diện web quản trị tại `http://localhost:8080/h2-console` |
| **File Storage (Local)** | `server/uploads/` | **Spring MultipartFile** + hệ thống file cục bộ | Lưu trữ và phục vụ tệp CV, chứng chỉ, bằng chứng khiếu nại qua `/api/files/*` |
| **Build & Package Tools** | — | **Apache Maven 3.8+** (Backend), **npm** (Frontend) | Quản lý thư viện, biên dịch và khởi chạy ứng dụng |

### 1.2. Client và Server giao tiếp qua framework / giao thức web nào?

- **Giao thức truyền tải:** **HTTP/1.1 RESTful API**, dữ liệu trao đổi ở định dạng **JSON** (riêng tính năng upload CV và bằng chứng dùng `multipart/form-data`).
- **Phía Client:** Không dùng thư viện nặng như Axios mà gọi trực tiếp **Fetch API** chuẩn của trình duyệt (đóng gói trong `client/src/api.js`), tự động đính kèm header `Authorization: Bearer <JWT>` vào mỗi request cần xác thực.
- **Cơ chế Proxy khi chạy Local:** Trong `client/vite.config.js`, **Vite Dev Server** đóng vai trò proxy nội bộ, tự động chuyển tiếp mọi request `/api/*` từ `http://localhost:5173/api/...` sang `http://localhost:8080/api/...` (giúp tránh xung đột CORS trong quá trình phát triển local).
- **Phía Server:** **Spring Web MVC** (`@RestController` chạy trên **Embedded Apache Tomcat**) tiếp nhận request, đi qua bộ lọc `JwtAuthFilter` (kiểm tra chữ ký JWT và vai trò RBAC trong `SecurityConfig`), gọi Repository thao tác DB và trả về JSON Response.

```text
Browser (React 18) ──HTTP/JSON──▶ Vite Dev Proxy (:5173) ──HTTP/JSON──▶ Spring Boot / Tomcat (:8080) ──JDBC──▶ H2 File DB
```

---

## 2. Yêu cầu môi trường 


- **Java JDK 21** (OpenJDK 21)
- **Apache Maven 3.8+** (`mvn`)
- **Node.js 18+ (khuyên dùng 20/22 LTS)** & **npm**


#### Ubuntu / Debian Linux
```bash
sudo apt update
sudo apt install -y openjdk-21-jdk maven nodejs npm
```
*(Nếu bản `nodejs` mặc định của Ubuntu cũ hơn 18, cài Node.js 22 LTS qua NodeSource:)*
```bash
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt install -y nodejs
```

#### Windows (dùng `winget` trong PowerShell)
```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Apache.Maven
winget install OpenJS.NodeJS.LTS
```

#### macOS (dùng Homebrew)
```bash
brew install openjdk@21 maven node
```

#### Kiểm tra sau khi cài đặt
```bash
java -version
mvn -version
node -v
npm -v
```

---

## 3. Hướng dẫn chạy Server và Client (Local)

Sau khi clone repository về máy (`git clone <repo-url>` và `cd` vào thư mục dự án), mở **2 cửa sổ Terminal** riêng biệt tại thư mục gốc dự án:

### Terminal 1 — Khởi động Backend Server (Spring Boot, cổng `8080`)

**Linux / macOS:**
```bash
cd server
mvn spring-boot:run
```
*(Nếu máy cài nhiều phiên bản Java và mặc định không phải JDK 21, chỉ định rõ `JAVA_HOME`:)*
```bash
cd server
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 mvn spring-boot:run
```

**Windows (PowerShell / CMD):**
```powershell
cd server
mvn spring-boot:run
```

Chờ thấy dòng `Started TutorAppApplication in ... seconds` là Server đã sẵn sàng tại **`http://localhost:8080`** (lần chạy đầu tiên hệ thống tự tạo đủ 14 bảng H2 tại `server/data/` và nạp sẵn toàn bộ dữ liệu mẫu).

### Terminal 2 — Khởi động Frontend Client (React + Vite, cổng `5173`)
```bash
cd client
npm install
npm run dev
```
Chờ thấy dòng `Local: http://localhost:5173/` là Client đã sẵn sàng.

### Kết nối qua trình duyệt
Mở trình duyệt (Chrome / Firefox / Edge) và truy cập:
- **Ứng dụng Web:** [http://localhost:5173](http://localhost:5173)
- **H2 Database Console (xem trực tiếp 14 bảng dữ liệu):** [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - **JDBC URL:** `jdbc:h2:file:./data/tutordb` *(lưu ý đổi từ mặc định `jdbc:h2:~/test`)*
  - **User Name:** `sa`
  - **Password:** *(để trống)*

---

## 4. Tài khoản Demo có sẵn (Mật khẩu chung: `123456`)

Trên trang **Đăng nhập**, bấm nút **`Đăng nhập nhanh ▾`** ở góc dưới bên phải form để chọn nhanh 1-click cho từng vai trò (hoặc nhập trực tiếp):

| Vai trò | Email | Mật khẩu | Tình trạng dữ liệu mẫu |
| :--- | :--- | :---: | :--- |
| **Phụ huynh (Parent)** | `parent@gmail.com` | `123456` | Có sẵn 1 lớp `Open` (đã có 1 ứng viên chờ duyệt) và 1 lớp `Matched` (chưa đánh giá để test `SP6`) |
| **Học sinh (Student)** | `student@gmail.com` | `123456` | Có sẵn 1 lớp `Open` (IELTS Speaking Online) |
| **Gia sư đã duyệt (Tutor)** | `tutor@gmail.com` | `123456` | Hồ sơ `Verified`, ví khả dụng `1.500.000đ`, tạm giữ `50.000đ`, có 1 bài quảng cáo `Published` & 1 bài `Pending` |
| **Gia sư chờ duyệt (Tutor)** | `tutor2@gmail.com` | `123456` | Hồ sơ `Pending`, ví `500.000đ` (dùng để test Admin `A1` duyệt hồ sơ) |
| **Quản trị viên (Admin)** | `admin@gmail.com` | `123456` | Có sẵn 1 hồ sơ chờ duyệt (`A1`), 1 bài quảng cáo chờ tiền kiểm (`A2`) và 1 khiếu nại chờ xử lý (`A3`) |

---

## 5. Kịch bản Demo đầy đủ 21 Use Case trong báo cáo

1. **Khách & Tài khoản chung (`U1`–`U5`, `SP7`):**
   - Xem Trang chủ, tìm kiếm ở **Bài đăng gia sư** (`SP7`), bấm xem chi tiết hồ sơ & đánh giá gia sư.
   - Thử **Đăng ký** (`U1`), **Đăng nhập** (`U2`), **Cập nhật thông tin / Đổi mật khẩu** (`U4`), **Gửi khiếu nại đính kèm tệp** (`U5`), **Đăng xuất** (`U3`).
2. **Luồng Gia sư (`T1`–`T6`):**
   - Đăng nhập `tutor@gmail.com` → vào **Ví tiền** (`T5`) → thử **Nạp tiền** (`T6`) qua cổng mô phỏng VNPay/MoMo/Stripe (bấm *Xác nhận thanh toán thành công* để thấy tiền cộng vào ví và ghi vào bảng `transactions`).
   - Vào **Tìm lớp** (`T2`) → lọc lớp → bấm **Xem chi tiết & Ứng tuyển** (`T3`) vào lớp IELTS Speaking → kiểm tra số dư khả dụng giảm 20% học phí và số dư tạm giữ (`Reserved`) tăng tương ứng.
   - Vào **Đăng quảng cáo** (`T4`) → bật *Bài nổi bật (50.000đ)* → gửi bài (trạng thái `Pending` chờ Admin duyệt).
   - Vào **Hồ sơ & CV** (`T1`) → tải file CV thật lên máy.
3. **Luồng Phụ huynh / Học sinh (`SP1`–`SP6`):**
   - Đăng nhập `parent@gmail.com` → vào **Quản lý yêu cầu** (`SP1`) → thử **Tạo yêu cầu** (`SP2`), **Cập nhật** (`SP3`), **Đóng yêu cầu** (`SP4` — tự động hoàn phí tạm giữ cho ứng viên).
   - Bấm **Xem ứng viên** (`SP5`) trên lớp Toán lớp 9 → bấm **Chấp nhận ghép lớp** → hệ thống chuyển lớp sang `Matched`, trừ phí tạm giữ của gia sư được chọn, hoàn phí cho ứng viên khác và gửi thông báo chuông 🔔 cho cả 2 bên.
   - Bấm **★ Đánh giá gia sư** (`SP6`) trên lớp đã `Matched` → hệ thống chặn đánh giá lần 2 (`reviews.request_id UNIQUE`) và tự tính lại `average_rating`.
4. **Luồng Quản trị viên (`A1`–`A3`):**
   - Đăng nhập `admin@gmail.com`:
     - **Duyệt hồ sơ (`A1`):** Duyệt (`Verified`) hoặc từ chối (`Rejected`) hồ sơ gia sư `Trần Hoàng Nam`.
     - **Duyệt bài đăng (`A2` — Tiền kiểm):** Thử bấm **Từ chối** bài nổi bật đang `Pending` → kiểm tra ví gia sư được **tự động hoàn 50.000đ** (giao dịch `Refund`).
     - **Quản lý khiếu nại (`A3`):** Xem chi tiết khiếu nại + giao dịch liên quan → tích chọn **Hoàn phí môi giới về ví gia sư** → bấm **Chấp nhận & Giải quyết**.

---

## 6. Reset lại dữ liệu mẫu (nếu muốn demo lại từ đầu)

Tắt Backend Server, xóa thư mục `server/data/` rồi khởi động lại Server — dữ liệu mẫu sẽ tự động được tạo lại sạch sẽ:
```bash
rm -rf server/data
```

---

## 7. Cần thêm những gì để Deploy lên Server thật & Giao tiếp bằng HTTPS?

Bản hiện tại tối ưu cho chạy local (HTTP). Để đưa hệ thống lên môi trường Production và giao tiếp bảo mật qua **HTTPS (TLS 1.3)**, cần bổ sung các thành phần sau:

### 7.1. Hạ tầng máy chủ & Tên miền
- **Server / Cloud:** Thuê VPS/VM (AWS EC2, Google Cloud Compute Engine, DigitalOcean) hoặc dùng nền tảng PaaS (Vercel cho Frontend + Render/Railway cho Backend).
- **Tên miền (Domain):** Mua tên miền (ví dụ `tutorfinder.vn`) và cấu hình bản ghi DNS `A` trỏ về địa chỉ IP public của máy chủ.

### 7.2. Reverse Proxy & Chứng chỉ SSL/TLS (Bật HTTPS)
- **Build bản production:**
  - Frontend: chạy `npm run build` tạo thư mục tĩnh `client/dist/`.
  - Backend: chạy `mvn package` tạo file thực thi `server/target/tutor-job-finding-1.0.0.jar` chạy nội bộ trên `127.0.0.1:8080`.
- **Cài đặt Reverse Proxy (Nginx hoặc Caddy):**
  - **Nginx + Let's Encrypt (Certbot):** Cấp chứng chỉ SSL/TLS miễn phí và tự động gia hạn cho domain. Nginx lắng nghe cổng `80` (tự động chuyển hướng HTTP → HTTPS) và cổng `443` (**HTTPS / TLS 1.3**), thực hiện *SSL Termination*:
    - Phục vụ trực tiếp các file tĩnh React từ `client/dist/`.
    - Chuyển tiếp (`proxy_pass`) mọi request `/api/*` sang Spring Boot nội bộ (`http://127.0.0.1:8080`).
  - *(Hoặc dùng **Caddy** để tự động cấp/gia hạn chứng chỉ HTTPS chỉ với 5 dòng cấu hình, hoặc bật **Cloudflare Proxy** phía trước).*

```text
Browser ══HTTPS (443 / TLS 1.3)══▶ Nginx Reverse Proxy ──┬── Static files (client/dist)
                                                         └── HTTP (internal) ──▶ Spring Boot (:8080) ──▶ PostgreSQL
```

### 7.3. Nâng cấp Database, File Storage & Bảo mật cho Production
- **Database thật:** Thay H2 bằng **PostgreSQL** hoặc **MySQL** độc lập (Managed DB như Supabase / AWS RDS hoặc Docker container có backup tự động hàng ngày). Tắt H2 Console (`spring.h2.console.enabled=false`) và dùng **Flyway/Liquibase** quản lý migration thay vì `ddl-auto=update`.
- **Lưu trữ file trên Cloud:** Thay thư mục `./uploads/` bằng **Object Storage** (AWS S3, Cloudflare R2, hoặc Supabase Storage) kèm Pre-signed URL bảo vệ file CV và bằng chứng.
- **Biến môi trường (Environment Variables):** Không để `app.jwt.secret`, mật khẩu DB hay khóa bí mật cổng thanh toán trong `application.properties`; nạp từ biến môi trường (`.env` / Secret Manager).
- **CORS & Tường lửa (Firewall):**
  - Giới hạn CORS trong `SecurityConfig.java` chỉ cho phép đúng domain HTTPS thật (`https://tutorfinder.vn`).
  - Cấu hình tường lửa (UFW / Security Group) chỉ mở cổng `22` (SSH), `80` (HTTP), `443` (HTTPS); khóa hoàn toàn cổng `8080` và cổng DB (`5432`/`3306`) khỏi truy cập trực tiếp từ Internet.
- **Cổng thanh toán thật:** Thay màn hình QR mô phỏng bằng tích hợp SDK/Webhook chính thức của **VNPay / MoMo / Stripe** có xác thực chữ ký HMAC-SHA512 trên callback URL HTTPS.
- **Quản lý tiến trình & Giám sát:** Chạy Spring Boot bằng **Docker Compose** hoặc **`systemd`** (tự khởi động lại nếu crash), kết hợp ghi log và cảnh báo (Prometheus/Grafana hoặc Sentry).
