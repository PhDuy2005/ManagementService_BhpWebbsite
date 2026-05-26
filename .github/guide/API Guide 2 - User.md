# API Guide 2 - User

## 1. Mục đích module

Module `User` dùng để quản lý tài khoản người dùng ở mức chung:
- lấy danh sách user
- lấy chi tiết user
- tạo user
- cập nhật user
- xóa user
- lấy danh sách user không phải học sinh

Đây là module tài khoản tổng quát. Nó khác với module `Student`, nơi có thêm nghiệp vụ riêng cho học sinh như `SID`, `Grade`, `Period`, `Attendance`.

## 2. Base path

`/api/v1/users`

## 3. Ghi chú chung cho frontend

- response thành công được bọc theo `RestResponse`
- `GET /api/v1/users` trả theo `ResultPaginationDTO`
- `password` chỉ dùng trong request create/update, không trả về ở response
- endpoint `GET /api/v1/users/non-students` phù hợp cho dropdown chọn:
  - `TA`
  - `TEACHER`
  - `COLAB_TEACHER`
  - hoặc user vận hành khác không phải `STUDENT`

## 4. Cấu trúc dữ liệu chính

### 4.1 `ResUserDTO`

```json
{
  "id": "uuid",
  "user_fullname": "Nguyen Van A",
  "user_phone_number": "0123456789",
  "fb_link": "https://facebook.com/a",
  "user_email": "a@example.com",
  "role": {
    "id": 2,
    "name": "TA",
    "description": "Tro giang",
    "active": true
  },
  "created_at": "2026-05-16T10:00:00Z",
  "updated_at": "2026-05-16T10:00:00Z",
  "created_by": "system",
  "updated_by": "system"
}
```

### 4.2 Response phân trang

```json
{
  "meta": {
    "page": 1,
    "pageSize": 10,
    "totalPages": 3,
    "totalItems": 25
  },
  "result": []
}
```

## 5. Danh sách API

### 5.1 GET `/api/v1/users`

Mục đích:
- lấy danh sách user có phân trang

Input format:
- query params hỗ trợ bởi `Pageable`
  - `page`
  - `size`
  - `sort`

Ví dụ:
```http
GET /api/v1/users?page=0&size=10&sort=createdAt,desc
```

Output format:
- `ResultPaginationDTO` với `result` là mảng `ResUserDTO`

Luồng ngắn:
- nhận query phân trang -> truy vấn bảng `USER` bằng `Pageable` -> map sang `ResUserDTO` -> dựng `meta` -> trả kết quả

### 5.2 GET `/api/v1/users/non-students`

Mục đích:
- lấy toàn bộ user có role khác `STUDENT`

Input format:
- không có request body
- không phân trang

Output format:
- mảng `ResUserDTO`

Luồng ngắn:
- truy vấn các user có role khác `STUDENT` -> loại user chưa có role -> map sang `ResUserDTO` -> trả kết quả

Ghi chú:
- endpoint này rất hợp để frontend dùng cho:
  - `EmployeeRATemplate`
  - `RecordAttendance`
  - `Penalty`

### 5.3 GET `/api/v1/users/{id}`

Mục đích:
- lấy chi tiết một user theo `UUID`

Input format:
- path variable `id`

Output format:
- `ResUserDTO`

Luồng ngắn:
- nhận `userUuid` -> tìm user trong DB -> map DTO -> trả kết quả

Ghi chú:
- service hiện tại không ném lỗi nếu không thấy user
- trong trường hợp không có dữ liệu, response có thể là `data = null`

### 5.4 POST `/api/v1/users`

Mục đích:
- tạo mới một user

Input format:

```json
{
  "fullName": "Nguyen Van A",
  "phoneNumber": "0123456789",
  "fbLink": "https://facebook.com/a",
  "email": "a@example.com",
  "password": "123456",
  "roleId": 1
}
```

Output format:
- `ResUserDTO`

Luồng ngắn:
- validate body -> kiểm tra email trùng -> kiểm tra `roleId` tồn tại -> mã hóa password -> lưu user -> trả DTO

Exception có thể trả về:
- `User with email '...' already exists`
- `Role with id ... does not exist`

### 5.5 PUT `/api/v1/users/{id}`

Mục đích:
- cập nhật user

Input format:
- path variable `id`
- body partial update

Ví dụ:

```json
{
  "fullName": "Nguyen Van B",
  "phoneNumber": "0987654321",
  "email": "b@example.com",
  "password": "new-password",
  "roleId": 2
}
```

Output format:
- `ResUserDTO`

Luồng ngắn:
- nhận `id` -> tìm user hiện tại -> nếu đổi email thì kiểm tra trùng -> nếu có `roleId` thì kiểm tra role tồn tại -> cập nhật field được gửi lên -> nếu có password thì mã hóa lại -> lưu DB -> trả kết quả

Exception có thể trả về:
- `User with id ... does not exist`
- `User with email '...' already exists`
- `Role with id ... does not exist`

### 5.6 DELETE `/api/v1/users/{id}`

Mục đích:
- xóa user theo `UUID`

Input format:
- path variable `id`

Output format:
- `204 No Content`

Luồng ngắn:
- nhận `userUuid` -> kiểm tra user tồn tại -> xóa khỏi DB -> trả `204`

Exception có thể trả về:
- `User with id ... does not exist`

## 6. Gợi ý frontend

### 6.1 Màn hình danh sách user
1. gọi `GET /api/v1/users`
2. đọc:
   - `data.meta`
   - `data.result`
3. dùng `page`, `size`, `sort` để phân trang

### 6.2 Màn hình chọn nhân sự không phải student
1. gọi `GET /api/v1/users/non-students`
2. hiển thị dropdown hoặc autocomplete theo:
   - `user_fullname`
   - `user_email`
   - `role.name`

### 6.3 Tạo user
1. load danh sách role nếu cần
2. gửi `POST /api/v1/users`
3. nếu thành công, quay về danh sách hoặc mở màn chi tiết

### 6.4 Cập nhật user
1. gọi `GET /api/v1/users/{id}`
2. gửi `PUT /api/v1/users/{id}`
3. hiển thị message lỗi nếu email trùng hoặc role không hợp lệ

## 7. Tóm tắt endpoint

| Method | Path | Mục đích |
|---|---|---|
| GET | `/api/v1/users` | Lấy danh sách user có phân trang |
| GET | `/api/v1/users/non-students` | Lấy toàn bộ user không phải student |
| GET | `/api/v1/users/{id}` | Lấy chi tiết user |
| POST | `/api/v1/users` | Tạo user |
| PUT | `/api/v1/users/{id}` | Cập nhật user |
| DELETE | `/api/v1/users/{id}` | Xóa user |
