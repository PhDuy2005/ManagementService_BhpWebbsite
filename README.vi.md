# BHP Website — Dịch vụ quản lý

[English](README.md) · **Tiếng Việt**



Dịch vụ nghiệp vụ lõi cho hoạt động quản lý cơ sở dạy thêm. Dịch vụ sở hữu thông tin định danh học sinh, người dùng và dữ liệu vận hành, đồng thời phân giải học sinh cho Exam Service qua gRPC.

[Kiến trúc hệ thống và tài liệu tích hợp](https://github.com/PhDuy2005/DoAn1_BhpWebsite/blob/main/README.vi.md)

## Chức năng

- Xác thực, phát hành JWT và quản lý người dùng.
- Đăng ký học sinh, cấu hình khối và khóa học.
- Tuần học, buổi học, mẫu thời khóa biểu và bản ghi điểm danh.
- Bài giảng trực tuyến, học liệu, chi phí, nhãn vi phạm và mẫu RA nhân sự.
- Phân giải học sinh theo năm học và mã học sinh qua `StudentResolverService.ResolveStudents`.

## Công nghệ

Java 17 · Spring Boot 4.0.5 · Spring Security · OAuth2 Resource Server · Spring Data JPA · MySQL · gRPC · Apache POI · Gradle

## Triển khai tích hợp

Sử dụng [DoAn1_BhpWebsite](https://github.com/PhDuy2005/DoAn1_BhpWebsite) để chạy toàn bộ hệ thống cùng cấu hình Docker Compose dùng chung.

```bash
git clone --recurse-submodules https://github.com/PhDuy2005/DoAn1_BhpWebsite.git
cd DoAn1_BhpWebsite
cp .env.example .env
# Chỉnh cấu hình phát triển trước khi chạy.
docker compose up --build -d
```

## Phát triển local

Gradle đọc protobuf từ `../proto/management/v1` trong repository chính. Clone repository tích hợp kèm submodule, khởi tạo DB `da1` (xem `db-dump/da1.sql`), thiết lập biến môi trường rồi chạy `./gradlew bootRun` trong `ManagementService/`. Windows: `./gradlew.bat bootRun`.

## Cấu hình

| Biến môi trường | Mặc định local / hướng dẫn |
| --- | --- |
| `MANAGEMENT_SERVER_PORT` | 8081 |
| `MANAGEMENT_GRPC_SERVER_PORT` | 9092 |
| `MANAGEMENT_GRPC_SERVER_ENABLED` | true |
| `MANAGEMENT_DB_URL` | jdbc:mysql://localhost:3306/da1 |
| `MANAGEMENT_DB_USERNAME` | thiết lập local |
| `MANAGEMENT_DB_PASSWORD` | thiết lập local |
| `JWT_SECRET` | khóa Base64 mới dùng chung |
| `MAIL_HOST / MAIL_USERNAME / MAIL_PASSWORD` | cấu hình SMTP tùy chọn |

Thiết lập biến trong môi trường tiến trình hoặc cấu hình chạy của IDE. Docker Compose đọc `.env` ở root; khi chạy độc lập, runtime có thể không tự đọc file này.

## API và tổ chức mã nguồn

Các nhóm REST gồm `/api/v1/auth`, `/api/v1/users`, `/api/v1/grades`, `/api/v1/study-weeks`, `/api/v1/lessons`, `/api/v1/attendances` và `/api/v1/learning-files`. Xem Swagger UI qua Gateway để biết method và schema cụ thể. Hợp đồng gRPC nằm trong [proto phân giải học sinh dùng chung](https://github.com/PhDuy2005/DoAn1_BhpWebsite/blob/main/proto/management/v1/student_resolver.proto).

Mã nguồn ứng dụng ở `src/main/java/com/DoAn1/ManagementService/`, bao gồm các REST controller và gRPC controller riêng. Không lưu mật khẩu DB, khóa JWT và thông tin SMTP vào Git.

## Build và kiểm tra

```bash
./gradlew clean build
```

Lệnh build chạy các bước kiểm tra đã cấu hình trong Gradle.

## Xác thực và phân quyền

Login trả access token và đặt refresh cookie HttpOnly; refresh kiểm tra token đã lưu và thay token mới, còn logout xóa token đã lưu và cookie. Thời hạn mặc định của cả hai token là 864000 giây và có thể cấu hình. Cookie builder không đặt tường minh Secure hoặc SameSite; cần rà soát chính sách cookie và TLS trước khi triển khai.

Security filter chain hiện cho phép mọi request ở tầng phân quyền HTTP; method security được bật nhưng điều này không chứng minh mọi endpoint được bảo vệ. Rà soát và kiểm thử phân quyền từng endpoint trước khi xử lý dữ liệu thật hoặc công khai dịch vụ. Management quản lý dữ liệu người dùng, học sinh và học tập; Exam quản lý dữ liệu thi. Resolver nhận năm học cùng danh sách mã học sinh và trả kết quả phân giải hoặc không phân giải theo proto dùng chung.

## Upload và bảo mật phát triển

Management mặc định giới hạn 50 MB mỗi file và 50 MB mỗi request multipart. Gateway mặc định 100 MB mỗi file và 110 MB mỗi request, nên giới hạn request phía sau vẫn có hiệu lực; overhead multipart làm kích thước file thực tế nhỏ hơn. Exam cũng dùng mặc định 50 MB cho upload PDF/OMR. Kiểm thử upload toàn luồng trước khi điều chỉnh giới hạn.

Compose và môi trường mẫu chỉ phục vụ phát triển. Tạo JWT secret Base64 mới bằng `openssl rand -base64 64`, cấu hình thống nhất cho Management và Exam, không lưu secret hay thông tin DB/SMTP vào Git. Dùng tài khoản database có quyền tối thiểu, giới hạn port và actuator, rà soát log và dữ liệu trước khi triển khai. Actuator Management mặc định công bố cả `env`, `beans`, `mappings`, và log ứng dụng mặc định DEBUG; cần thu hẹp theo môi trường. Rà soát dữ liệu định danh trong dump và initializer trước khi chia sẻ. Không dùng dữ liệu học sinh thật làm demo.
