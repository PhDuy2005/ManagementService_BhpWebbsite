# API Guide 12 - Record Attendance

## 1. Mục đích module

Module `Record Attendance` phục vụ điểm danh / chấm công cho đối tượng không phải học sinh.

Theo nghiệp vụ hiện tại:
- `Attendance` dùng cho học sinh
- `RecordAttendance` dùng cho:
  - `TEACHER`
  - `TA`
  - `COLAB_TEACHER`
  - và nói chung là mọi user có role khác `STUDENT`

Module này phục vụ ghi nhận:
- user nào tham gia lesson nào
- thời điểm chấm công
- số phút được tính công
- overtime

## 2. Ghi chú nghiệp vụ quan trọng

- `RecordAttendance` không áp dụng cho `STUDENT`
- mỗi cặp `user + lesson` chỉ có tối đa 1 record attendance
- `lessonTime`:
  - không được âm
  - là số phút công nhận cho record đó
- `overtime`:
  - được phép âm
  - dùng để biểu diễn đi trễ / về sớm

## 3. Ghi chú chung cho frontend

- Base path của module: `/api/management/v1/record-attendances`
- Response thành công được bọc theo `RestResponse`
- Module này hiện có:
  - CRUD record attendance
  - thống kê theo tuần cho từng user
  - thống kê theo tuần cho toàn bộ user không phải student

## 4. Format response chung

### 4.1 Response thành công

```json
{
  "statusCode": 200,
  "error": null,
  "message": "Mo ta API",
  "data": {}
}
```

## 5. Cấu trúc dữ liệu chính

### 5.1 Cấu trúc `ResRecordAttendanceDTO`

```json
{
  "ra_attd_uuid": "019ee111-d60d-7607-b06c-baea94cdf4c9",
  "user": {
    "user_uuid": "019ee000-d60d-7607-b06c-baea94cdf4c9",
    "user_fullname": "Tran Van B",
    "user_email": "ta1@example.com",
    "role_name": "TA"
  },
  "ra_attd_time": "2026-05-16T17:40:00",
  "lesson": {
    "lesson_uuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
    "week_uuid": "019dc888-d60d-7607-b06c-baea94cdf4c9",
    "week_number": 20,
    "school_year": 2026,
    "lesson_type_uuid": "019dc555-d60d-7607-b06c-baea94cdf4c9",
    "lesson_type_name": "Đại số 12",
    "lesson_date": "2026-05-17",
    "lesson_start_time": "07:15:00"
  },
  "ra_lesson_time": 180,
  "ra_overtime": -15,
  "created_at": "2026-05-16T17:40:00Z",
  "updated_at": "2026-05-16T17:40:00Z",
  "created_by": "system",
  "updated_by": "system"
}
```

### 5.2 Cấu trúc `ResRecordAttendanceWeeklySummaryDTO`

```json
{
  "user_uuid": "019ee000-d60d-7607-b06c-baea94cdf4c9",
  "user_fullname": "Tran Van B",
  "user_email": "ta1@example.com",
  "role_name": "TA",
  "week_uuid": "019dc888-d60d-7607-b06c-baea94cdf4c9",
  "week_number": 20,
  "school_year": 2026,
  "lesson_type_summaries": [
    {
      "lesson_type_uuid": "019dc555-d60d-7607-b06c-baea94cdf4c9",
      "lesson_type_name": "Đại số 12",
      "record_count": 2,
      "total_lesson_time": 360,
      "total_overtime": -15,
      "records": []
    }
  ],
  "total_records": 3,
  "total_lesson_time": 540,
  "total_overtime": 0
}
```

## 6. Danh sách API

### 6.1 GET `/api/management/v1/record-attendances`

#### Mục đích
Lấy toàn bộ danh sách `RecordAttendance`.

#### Input format

Không có request body.

#### Output format

Response là mảng `ResRecordAttendanceDTO`.

#### Mô tả luồng

Nhận request -> truy vấn toàn bộ bảng `RECORD_ATTENDANCE` -> map từng bản ghi sang `ResRecordAttendanceDTO` -> trả kết quả

#### Exception có thể trả về

- Hiện tại API này không có validate nghiệp vụ riêng

---

### 6.2 GET `/api/management/v1/record-attendances/{id}`

#### Mục đích
Lấy chi tiết một `RecordAttendance` theo `UUID`.

#### Input format

Path variable:
- `id`: `UUID` của record attendance

#### Output format

Response là một `ResRecordAttendanceDTO`.

#### Mô tả luồng

Nhận `recordAttendanceUuid` -> tìm record trong DB theo id -> map sang `ResRecordAttendanceDTO` -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Record attendance with id ... does not exist`

---

### 6.3 POST `/api/management/v1/record-attendances`

#### Mục đích
Tạo mới một `RecordAttendance`.

#### Input format

Request body:

```json
{
  "userUuid": "019ee000-d60d-7607-b06c-baea94cdf4c9",
  "lessonUuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
  "recordAttendanceTime": "2026-05-16T17:40:00",
  "lessonTime": 180,
  "overtime": -15
}
```

`recordAttendanceTime` là optional.
Nếu không truyền:
- backend tự gán `LocalDateTime.now()`

#### Validate input

- `userUuid`: bắt buộc
- `lessonUuid`: bắt buộc
- `lessonTime`: bắt buộc, `>= 0`
- `overtime`: bắt buộc

#### Validate nghiệp vụ khi tạo

Backend kiểm tra:
- user tồn tại
- lesson tồn tại
- user có role khác `STUDENT`
- chưa có record attendance trùng theo cặp `user + lesson`

#### Output format

Response là một `ResRecordAttendanceDTO`.

#### Mô tả luồng

Tạo record attendance -> validate request body -> tìm user theo `userUuid` -> tìm lesson theo `lessonUuid` -> kiểm tra user có role hợp lệ không -> kiểm tra trùng `user + lesson` -> nếu không truyền `recordAttendanceTime` thì dùng thời gian hiện tại -> lưu record xuống DB -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `userUuid khong duoc de trong`
  - `lessonUuid khong duoc de trong`
  - `lessonTime khong duoc de trong`
  - `lessonTime khong duoc nho hon 0`
  - `overtime khong duoc de trong`
  - `User chua co role, khong the ghi record attendance`
  - `Record attendance khong ap dung cho student`
  - `Nhan su da co record attendance cho lesson nay`
- `400/404` tùy global exception handler hiện tại
  - `User with user_uuid ... does not exist`
  - `Lesson with id ... does not exist`

#### Ghi chú nghiệp vụ

- `overtime` có thể âm
- ví dụ:
  - `-15` nghĩa là đi trễ / về sớm 15 phút

---

### 6.4 PUT `/api/management/v1/record-attendances/{id}`

#### Mục đích
Cập nhật một `RecordAttendance`.

#### Input format

Path variable:
- `id`: `UUID` của record attendance

Request body:

```json
{
  "userUuid": "019ee000-d60d-7607-b06c-baea94cdf4c9",
  "lessonUuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
  "recordAttendanceTime": "2026-05-16T17:45:00",
  "lessonTime": 180,
  "overtime": 0
}
```

#### Validate input

- tất cả field đều optional
- nếu có `lessonTime` thì phải `>= 0`
- `overtime` nếu có thì được phép âm

#### Validate nghiệp vụ khi update

Backend sẽ:
- resolve user mới nếu có `userUuid`
- resolve lesson mới nếu có `lessonUuid`
- kiểm tra lại user không phải `STUDENT`
- kiểm tra lại trùng `user + lesson`

#### Output format

Response là một `ResRecordAttendanceDTO`.

#### Mô tả luồng

Cập nhật record attendance -> tìm record hiện tại theo id -> xác định user, lesson, thời gian, lessonTime, overtime sau update -> validate user không phải student -> validate unique `user + lesson` -> cập nhật entity -> lưu DB -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `lessonTime khong duoc nho hon 0`
  - `User chua co role, khong the ghi record attendance`
  - `Record attendance khong ap dung cho student`
  - `Nhan su da co record attendance cho lesson nay`
- `400/404` tùy global exception handler hiện tại
  - `Record attendance with id ... does not exist`
  - `User with user_uuid ... does not exist`
  - `Lesson with id ... does not exist`

---

### 6.5 DELETE `/api/management/v1/record-attendances/{id}`

#### Mục đích
Xóa một `RecordAttendance`.

#### Input format

Path variable:
- `id`: `UUID` của record attendance

#### Output format

HTTP status:
- `204 No Content`

Body:
- không có body

#### Mô tả luồng

Nhận `recordAttendanceUuid` -> tìm record trong DB theo id -> xóa record -> trả `204 No Content`

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Record attendance with id ... does not exist`

---

### 6.6 GET `/api/management/v1/record-attendances/user/{userUuid}/weekly-summary`

#### Mục đích
Thống kê record attendance theo tuần cho một user không phải student.

#### Input format

Path variable:
- `userUuid`: `UUID` của user

Query params:
- `schoolYear`: bắt buộc
- `weekNumber`: bắt buộc

Ví dụ:

```http
GET /api/management/v1/record-attendances/user/019ee000-d60d-7607-b06c-baea94cdf4c9/weekly-summary?schoolYear=2026&weekNumber=20
```

#### Output format

Response là một `ResRecordAttendanceWeeklySummaryDTO`.

#### Mô tả luồng

Thống kê tuần theo user -> tìm user theo `userUuid` -> kiểm tra user không phải student -> lấy tất cả record attendance của user trong `schoolYear` -> lọc theo `weekNumber` -> nhóm theo `LessonType` -> tính:
  - `recordCount`
  - `totalLessonTime`
  - `totalOvertime`
-> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `User chua co role, khong the ghi record attendance`
  - `Record attendance khong ap dung cho student`
- `400/404` tùy global exception handler hiện tại
  - `User with user_uuid ... does not exist`

#### Ghi chú cho frontend

- Hiện tại endpoint này dùng path variable cho `userUuid`
- Nếu sau này cần đồng nhất với kiểu API report dùng param, có thể bổ sung endpoint param-based tương tự module `Attendance`

---

### 6.7 GET `/api/management/v1/record-attendances/weekly-summary`

#### Mục đích
Thống kê record attendance theo tuần cho toàn bộ user không phải student.

#### Input format

Query params:
- `schoolYear`: bắt buộc
- `weekNumber`: bắt buộc

Ví dụ:

```http
GET /api/management/v1/record-attendances/weekly-summary?schoolYear=2026&weekNumber=20
```

#### Output format

Response là mảng `ResRecordAttendanceWeeklySummaryDTO`, mỗi phần tử ứng với một user không phải student.

#### Mô tả luồng

Thống kê tuần cho toàn bộ non-student user -> lấy tất cả record attendance trong `schoolYear` -> lấy danh sách user có role khác `STUDENT` -> với từng user, build weekly summary theo `weekNumber` -> nhóm theo `LessonType` -> tính tổng record, tổng phút công, tổng overtime -> trả kết quả

#### Exception có thể trả về

- Hiện tại API này không có validate nghiệp vụ riêng ngoài lỗi framework nếu query param sai format

#### Ghi chú cho frontend

- API này trả cả user không có record trong tuần
- với các user đó:
  - `totalRecords = 0`
  - `totalLessonTime = 0`
  - `totalOvertime = 0`
  - `lessonTypeSummaries = []`

## 7. Giải thích cách hiểu `lessonTime` và `overtime`

### 7.1 `lessonTime`

Là số phút công nhận cho record đó.

Ví dụ:
- lesson diễn ra 180 phút
- user tham gia đủ
- `lessonTime = 180`

### 7.2 `overtime`

Là phần chênh lệch công ngoài chuẩn hoặc âm do thiếu thời gian.

Ví dụ:
- `overtime = 30`: tăng ca 30 phút
- `overtime = -15`: đi trễ hoặc về sớm 15 phút

## 8. Luồng frontend đề xuất

### 8.1 Ghi nhận chấm công cho một lesson

1. Chọn user không phải student
2. Chọn lesson
3. Nhập:
   - thời điểm chấm công
   - `lessonTime`
   - `overtime`
4. Gửi `POST /api/management/v1/record-attendances`

### 8.2 Xem thống kê tuần của một user

1. Gọi `GET /api/management/v1/record-attendances/user/{userUuid}/weekly-summary?...`
2. Hiển thị:
   - tổng số record
   - tổng phút công
   - tổng overtime
   - nhóm theo `LessonType`

### 8.3 Xem thống kê tuần của toàn bộ non-student user

1. Gọi `GET /api/management/v1/record-attendances/weekly-summary?...`
2. Hiển thị danh sách summary cho từng user
3. Có thể lọc thêm ở frontend theo:
   - role
   - `totalRecords > 0`

## 9. Danh sách endpoint tóm tắt

| Method | Path | Mục đích |
|------|------|------|
| GET | `/api/management/v1/record-attendances` | Lấy danh sách record attendance |
| GET | `/api/management/v1/record-attendances/{id}` | Lấy chi tiết record attendance |
| POST | `/api/management/v1/record-attendances` | Tạo record attendance |
| PUT | `/api/management/v1/record-attendances/{id}` | Cập nhật record attendance |
| DELETE | `/api/management/v1/record-attendances/{id}` | Xóa record attendance |
| GET | `/api/management/v1/record-attendances/user/{userUuid}/weekly-summary` | Thống kê tuần cho một user |
| GET | `/api/management/v1/record-attendances/weekly-summary` | Thống kê tuần cho toàn bộ non-student user |
