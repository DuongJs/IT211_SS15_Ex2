# Phần 1: Phân tích logic

## Sự khác biệt cơ bản giữa cơ chế bảo vệ CSRF dành cho ứng dụng web truyền thống và ứng dụng REST API
1. **Ứng dụng web truyền thống (Session-based, Form-based):**
   - Sự xác thực (Authentication) thường dựa trên **Session Cookie** (như `JSESSIONID`).
   - Các trình duyệt web được thiết kế để tự động gửi các cookie này đi kèm với **bất kỳ** request nào gửi tới domain phát hành cookie, dù request này được kích hoạt ở website (domain) khác.
   - Kẻ tấn công có thể tạo ra một trang web độc hại, lừa người dùng nhấp vào link, và trình duyệt của người dùng sẽ gửi request kèm theo cookie hợp lệ một cách tự động -> Do đó rất cần **cơ chế bảo vệ CSRF** (bằng cách gửi kèm mã CSRF token ở form ẩn).

2. **Ứng dụng REST API (Stateless/Token-based) (Ví dụ: Mobile App, SPA):**
   - Thay vì dùng Session tĩnh, quy trình xác thực thường dùng **Token** (ví dụ: JWT - JSON Web Token).
   - Token này thường được lưu dưới dạng LocalStorage, AsyncStorage (ở mobile) và được client **chủ động đính kèm** vào header của từng HTTP request (ví dụ: `Authorization: Bearer <token>`).
   - Trình duyệt và ứng dụng trên điện thoại di động sẽ **không tự động gửi token** nếu người dùng vô ý click vào link lạ giống như gửi cookie. Do đó, request giả mạo từ bên thứ 3 (như tấn công CSRF) sẽ bị thất bại do không có Token đi kèm request.

## Tại sao vô hiệu hóa CSRF mù quáng lại dẫn đến rủi ro?
- Nếu chúng ta vô hiệu hóa hoàn toàn CSRF trên một ứng dụng **vẫn còn các luồng đăng nhập dựa trên Session/Cookie**, nó sẽ tự động mở toang cảnh cửa cho kẻ xấu. 
- Ngay cả với ứng dụng REST API dùng framework kết hợp web truyền thống, việc tắt CSRF có nguy cơ nếu các frontend gửi Ajax lên backend nhưng phương thức xác thực lại thông qua **Cookie** thay vì API Header (Ví dụ: Dùng Cookie để giữ JWT Token (Cookie-based JWT) chứ không lưu ở LocalStorage). 
- Một khi trình duyệt tự động gửi những cookie đó qua tấn công mồi nhử Cross-Site, mọi endpoint POST/PUT/DELETE trên ứng dụng của chúng ta sẽ không còn được bảo vệ và kẻ xấu có thể thực hiện những hành động thay tài khoản nạn nhân (chuyển tiền, xóa dữ liệu, đổi mật khẩu).
- Do đó, để tắt CSRF một cách an toàn, ta cần đảm bảo 100% rằng API sử dụng mô hình Stateless và hoàn toàn không phụ thuộc vào phương thức gắn thông tin danh tính tự động (Cookie). Nếu lưu token bằng Cookie để dùng chung với ứng dụng Web, ta cần bật tính năng gửi/kiểm tra Token CSRF như `CookieCsrfTokenRepository` theo dạng "Double-Submit Cookie" để thiết lập phòng giáp chặt chẽ.

