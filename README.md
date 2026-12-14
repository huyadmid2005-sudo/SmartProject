# SmartProject v1.0 — Portfolio demo candidate

Full-stack project management: Java 21 / Spring Boot / Next.js / MySQL / FastAPI. This is the cumulative release candidate, not a production-certified release.

## Chạy trên Windows
1. Giải nén, mở Docker Desktop và Terminal tại thư mục chứa compose.yaml.
2. Nếu nâng cấp từ Stage 5–7, sao chép .env cũ vào đây trước khi chạy để giữ dữ liệu và mật khẩu.
3. `powershell -ExecutionPolicy Bypass -File .\start.ps1`
4. `docker compose ps` và `curl.exe -i http://localhost:8081/actuator/health`.
5. Mở http://localhost:3001/login. Tài khoản pm@smartproject.example; mật khẩu lấy bằng `Get-Content .env | Select-String "^DEV_PASSWORD="`.

Không chạy down -v nếu muốn giữ dữ liệu. SmartDesk sử dụng port 3000/8080, SmartProject 3001/8081. MySQL và AI không mở cổng ra host. CORS được chỉ định trực tiếp; SQL dùng UTF-8/utf8mb4. Không cần API key.

## Mới trong v1.0
- Sprint: thêm task chưa thuộc Sprint vào Sprint PLANNED; kết thúc Sprint ACTIVE, giữ điểm hoàn thành, đưa task chưa hoàn thành ra khỏi Sprint (giữ trạng thái công việc).
- Checklist: PM hoặc người được giao thêm và đánh dấu hoàn thành; không sửa task DONE.
- Ghi thời gian cá nhân: nhập khoảng thời gian, chuyển giờ địa phương sang UTC; khóa và kiểm tra trùng giờ trên backend.
- Chi phí: PM gửi đề nghị, Director duyệt/từ chối (không tự duyệt); chỉ chi phí đã duyệt được tổng hợp. Giao diện nhập nhanh bằng hộp thoại trình duyệt.
- Cấu hình phiên bản, AI healthcheck và script bổ sung AI token khi nâng cấp.

## Giới hạn
Chưa chạy Maven build, Next production build, MySQL schema thực tế hoặc Docker end-to-end trong môi trường tạo gói. Không khẳng định chạy ổn định. Chưa có refresh token, reset mật khẩu, quản lý tài liệu/upload, nghiệm thu/đóng dự án, Timesheet theo tuần và phê duyệt, đầy đủ CRUD, WebSocket, Redis, RAG/LLM hoặc mô hình ML huấn luyện. Stakeholder chưa có quyền đọc dự án; API kiểm tra quyền nhưng UI chưa ẩn hết nút không có quyền. AI là thuật toán quy tắc và tìm kiếm từ khóa. Giao diện SPA, một số màn hình và chức năng nâng cao trong tài liệu thiết kế chưa hiện thực hóa. API.md là hợp đồng thiết kế, không phải toàn bộ endpoint đã triển khai.

## Kịch bản demo
PM mở ECOM, tạo Task, phân công thành viên. Thành viên đăng nhập để cập nhật tiến độ, checklist, gửi kiểm tra. PM duyệt kết quả, xem Kanban/Gantt và AI Insights. PM thêm task vào Sprint dự kiến, khởi động hoặc kết thúc Sprint; ghi nhận khoản chi và Director phê duyệt. Chỉ thử chuyển trạng thái hợp lệ.

Tài khoản: admin, director, pm, leader, member, ba, stakeholder, dev2 (đều @smartproject.example); dùng mật khẩu DEV_PASSWORD của lần khởi tạo đầu tiên.

## Lỗi khi chạy
`docker compose logs --tail=100 backend` hoặc `docker compose logs --tail=100 frontend`. Build riêng: `docker compose build backend`, `docker compose build frontend`. Kiểm tra CORS bằng `curl.exe -i -H "Origin: http://localhost:3001" http://localhost:8081/actuator/health`. Nếu tiếng Việt sai, kiểm tra file SQL và dữ liệu gốc trước khi xóa volume.
