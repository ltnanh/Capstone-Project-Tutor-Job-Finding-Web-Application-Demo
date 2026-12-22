# Hướng dẫn Demo & Tài khoản mẫu

## 1. Tài khoản mẫu (Mật khẩu chung: `123456`)

Hệ thống tự động khởi tạo sẵn dữ liệu mẫu và 5 tài khoản ở lần chạy đầu tiên (có thể chọn nhanh qua nút **`Đăng nhập nhanh ▾`** trên trang Đăng nhập):

| Vai trò | Email | Mật khẩu | Dữ liệu mẫu có sẵn |
| :--- | :--- | :---: | :--- |
| **Phụ huynh** | `parent@gmail.com` | `123456` | 1 yêu cầu đang mở (có 1 ứng viên chờ duyệt) và 1 lớp đã ghép (chưa đánh giá) |
| **Học sinh** | `student@gmail.com` | `123456` | 1 yêu cầu đang mở (IELTS Speaking trực tuyến) |
| **Gia sư (Đã xác minh)** | `tutor@gmail.com` | `123456` | Hồ sơ đã xác minh, ví khả dụng `1.500.000đ`, tạm giữ `50.000đ`, 1 bài quảng cáo đã đăng & 1 bài chờ duyệt |
| **Gia sư (Chờ duyệt)** | `tutor2@gmail.com` | `123456` | Hồ sơ chờ xác minh, ví `500.000đ` |
| **Quản trị viên** | `admin@gmail.com` | `123456` | Có sẵn 1 hồ sơ gia sư, 1 bài quảng cáo và 1 khiếu nại chờ xử lý |

---

## 2. Kịch bản kiểm thử các luồng chính

1. **Khách & Tài khoản chung:**
   - Xem Trang chủ, tìm kiếm và lọc tại **Bài đăng gia sư**, xem hồ sơ chi tiết và đánh giá gia sư.
   - Thực hiện Đăng ký, Đăng nhập, Cập nhật thông tin cá nhân, Đổi mật khẩu, Gửi khiếu nại kèm tệp bằng chứng, Đăng xuất.
2. **Gia sư (`tutor@gmail.com`):**
   - **Ví tiền:** Nạp tiền qua cổng thanh toán mô phỏng (VNPay / MoMo / Stripe) và kiểm tra lịch sử giao dịch.
   - **Tìm lớp & Ứng tuyển:** Lọc lớp đang mở, ứng tuyển vào lớp IELTS Speaking (hệ thống tạm giữ 20% học phí từ số dư khả dụng).
   - **Đăng quảng cáo:** Tạo bài đăng nổi bật (phí `50.000đ`), bài chuyển sang trạng thái chờ duyệt.
   - **Hồ sơ & CV:** Tải tệp CV/chứng chỉ lên hệ thống và gửi duyệt lại.
3. **Phụ huynh / Học sinh (`parent@gmail.com`):**
   - **Quản lý yêu cầu:** Tạo mới, cập nhật, hoặc đóng yêu cầu (tự động hoàn phí tạm giữ cho ứng viên).
   - **Ghép lớp:** Mở danh sách ứng viên lớp Toán lớp 9 → Chấp nhận ghép lớp (khấu trừ phí gia sư được chọn, hoàn phí ứng viên khác, gửi thông báo).
   - **Đánh giá:** Chấm điểm 1–5 sao và nhận xét cho lớp đã ghép (mỗi lớp chỉ được đánh giá 1 lần).
4. **Quản trị viên (`admin@gmail.com`):**
   - **Duyệt hồ sơ:** Xem CV và phê duyệt/từ chối hồ sơ gia sư `Trần Hoàng Nam`.
   - **Duyệt bài đăng:** Phê duyệt hoặc từ chối bài quảng cáo chờ duyệt (từ chối bài nổi bật tự động hoàn `50.000đ` về ví gia sư).
   - **Quản lý khiếu nại:** Kiểm tra bằng chứng và giao dịch liên quan, xử lý khiếu nại kèm tùy chọn hoàn phí môi giới.

---

## 3. Khôi phục dữ liệu mẫu ban đầu

Dừng Backend Server, xóa thư mục `server/data/` rồi khởi động lại:

```bash
rm -rf server/data
```
