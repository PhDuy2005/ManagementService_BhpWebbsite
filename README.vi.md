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

Các lệnh dựa trên cấu hình build/CI của dự án; chưa được thực thi trong lượt soạn tài liệu này.
