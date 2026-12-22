# Tutor Job Finding Web Application

Nền tảng web kết nối Học sinh, Phụ huynh và Gia sư theo kiến trúc **MVC (Client–Server)**, hỗ trợ đăng yêu cầu tìm gia sư, xác minh hồ sơ/CV, ghép lớp với cơ chế ví tạm giữ phí môi giới, tiền kiểm bài quảng cáo, đánh giá và xử lý khiếu nại.

---

## 1. Kiến trúc & Công nghệ

| Thành phần | Thư mục | Công nghệ | Cổng mặc định |
| :--- | :--- | :--- | :---: |
| **Frontend** | `client/` | React 18, Vite 5, CSS, Fetch API | `5173` |
| **Backend** | `server/` | Java 21, Spring Boot 3.4 (Spring Web MVC, Embedded Tomcat 10.1, Spring Security 6, JWT, BCrypt, Spring Data JPA / Hibernate) | `8080` |
| **Database** | `server/data/` | H2 Database (lưu file cục bộ, chế độ tương thích PostgreSQL) | Nhúng trong Server |
| **File Storage** | `server/uploads/` | Lưu trữ tệp cục bộ qua Spring `MultipartFile` | — |

**Giao tiếp Client – Server:**
- Trao đổi qua **HTTP RESTful API** (JSON và `multipart/form-data` khi tải tệp), xác thực bằng `Authorization: Bearer <JWT>`.
- Trong môi trường local, **Vite Dev Server** đóng vai trò proxy chuyển tiếp `/api/*` từ `localhost:5173` sang `localhost:8080`.

```text
Browser (React 18) ──HTTP/JSON──▶ Vite Proxy (:5173) ──HTTP/JSON──▶ Spring Boot / Tomcat (:8080) ──JDBC──▶ H2 DB
```

---

## 2. Yêu cầu môi trường

- **Java JDK 21**
- **Apache Maven 3.8+**
- **Node.js 18+** & **npm**

### Cài đặt nhanh

**Ubuntu / Debian:**
```bash
sudo apt update
sudo apt install -y openjdk-21-jdk maven nodejs npm
```
*(Nếu cần Node.js 22 LTS qua NodeSource:)*
```bash
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt install -y nodejs
```

**Windows (PowerShell):**
```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Apache.Maven
winget install OpenJS.NodeJS.LTS
```

**macOS (Homebrew):**
```bash
brew install openjdk@21 maven node
```

---

## 3. Cài đặt & Chạy Local

Clone repository và mở **2 cửa sổ Terminal** tại thư mục gốc dự án:

### Terminal 1 — Backend (Spring Boot)
```bash
cd server
mvn spring-boot:run
```
*(Nếu máy cài nhiều bản JDK, chỉ định JDK 21: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 mvn spring-boot:run`)*

Server khởi chạy tại **`http://localhost:8080`**. Ở lần chạy đầu tiên, hệ thống tự động tạo 14 bảng dữ liệu cùng một số tài khoản và dữ liệu mẫu (có thể chọn qua nút **`Đăng nhập nhanh ▾`** trên trang Đăng nhập; xem chi tiết tại [DEMO_GUIDE.md](./DEMO_GUIDE.md)).

### Terminal 2 — Frontend (React + Vite)
```bash
cd client
npm install
npm run dev
```

### Truy cập trên trình duyệt
- **Ứng dụng Web:** [http://localhost:5173](http://localhost:5173)
- **H2 Database Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - `JDBC URL`: `jdbc:h2:file:./data/tutordb`
  - `User Name`: `sa`
  - `Password`: *(để trống)*

---

## 4. Triển khai Production (HTTPS)

Để đưa ứng dụng lên máy chủ thật và giao tiếp bảo mật qua **HTTPS (TLS 1.3)**, cần thực hiện các bước sau:

1. **Build ứng dụng:**
   - Frontend: `cd client && npm run build` (xuất file tĩnh tại `client/dist/`).
   - Backend: `cd server && mvn package -DskipTests` (xuất file `.jar` chạy nội bộ tại `127.0.0.1:8080`).
2. **Reverse Proxy & SSL/TLS (HTTPS):**
   - Trỏ tên miền (DNS `A`) về IP máy chủ (VPS / AWS EC2 / GCP).
   - Cài **Nginx + Certbot (Let's Encrypt)** hoặc **Caddy** lắng nghe cổng `80` (redirect sang `443`) và `443` (HTTPS): phục vụ file tĩnh từ `client/dist/` và `proxy_pass` `/api/*` sang `http://127.0.0.1:8080`.
3. **Cấu hình Database & Lưu trữ:**
   - Chuyển sang **PostgreSQL / MySQL** độc lập (kèm backup định kỳ và Flyway/Liquibase), tắt H2 Console (`spring.h2.console.enabled=false`).
   - Chuyển lưu tệp CV/bằng chứng từ `./uploads/` sang **Object Storage** (AWS S3 / Cloudflare R2 / Supabase Storage).
4. **Bảo mật & Vận hành:**
   - Đưa `JWT_SECRET`, thông tin DB và khóa cổng thanh toán thật (VNPay / MoMo / Stripe kèm xác thực chữ ký webhook) vào **biến môi trường**.
   - Giới hạn CORS về đúng domain HTTPS, chỉ mở cổng tường lửa `22, 80, 443` (chặn truy cập trực tiếp cổng `8080` và DB từ bên ngoài), và chạy Backend bằng **Docker** hoặc **`systemd`**.
