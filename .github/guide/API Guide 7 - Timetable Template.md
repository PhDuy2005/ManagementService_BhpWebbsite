# API Guide 7 - Timetable Template

## 1. Mục đích module

Module `Timetable Template` phục vụ quản lý template lịch học tuần.

Theo nghiệp vụ hiện tại:
- đây là template lịch học tuần, không phải `Lesson` thực tế
- template dùng để mô tả các khung giờ học có thể chọn trong tuần theo từng `Grade`
- `Period` có thể tham chiếu tới template này để học sinh xem option lịch học
- khi tạo `StudyWeek`, backend sẽ dựa vào `TimetableTemplate` đang hiệu lực để sinh ra `Lesson` thực tế

## 2. Ghi chú nghiệp vụ quan trọng

- `TimetableTemplate` độc lập với `Lesson`
- sửa template không được làm thay đổi ngược các `Lesson` đã tồn tại trước đó
- mỗi template gắn với:
  - `Grade`
  - `schoolYear`
  - `applyFrom`
  - `active`
- mỗi item trong template mô tả:
  - `LessonType`
  - `dayOfWeek`
  - `startTime`
  - `sortOrder`
- nếu update có gửi `items`, backend sẽ thay toàn bộ danh sách item cũ, không merge từng item
- không được xóa `TimetableTemplate` nếu đã có `Period` đang gắn template đó

### 2.1 Ý nghĩa “template hiện hành”

Các API lấy template theo grade hoặc theo student đang dùng khái niệm `template hiện hành`.

Backend hiểu `template hiện hành` là:
- `active = true`
- `applyFrom <= ngày hiện tại`
- nếu có nhiều template cùng hợp lệ cho một grade:
  - ưu tiên `applyFrom` mới nhất
  - nếu vẫn trùng thì ưu tiên `schoolYear` lớn hơn

## 3. Ghi chú chung cho frontend

- Base path của module: `/api/management/v1/timetable-templates`
- Response thành công được bọc theo `RestResponse`
- Module này hiện trả danh sách toàn bộ, chưa có phân trang
- Có liên quan trực tiếp tới:
  - `Grade`
  - `LessonType`
  - `Period`
  - `StudyWeek`
  - `Lesson`

## 4. Format response chung

### 4.1 Response thành công

```json
{
  "statusCode": 200,
  "error": null,
  "message": "Mô tả API",
  "data": {}
}
```

### 4.2 Cấu trúc `ResTimetableTemplateDTO`

```json
{
  "timetable_template_uuid": "019dc333-d60d-7607-b06c-baea94cdf4c9",
  "timetable_template_name": "K12-2026-DEFAULT",
  "grade": {
    "id": 3,
    "name": "K12"
  },
  "school_year": 2026,
  "apply_from": "2026-01-01",
  "active": true,
  "items": [
    {
      "timetable_template_item_uuid": "019dc444-d60d-7607-b06c-baea94cdf4c9",
      "lesson_type_uuid": "019dc555-d60d-7607-b06c-baea94cdf4c9",
      "lesson_type_name": "Đại số 12",
      "day_of_week": "SUNDAY",
      "start_time": "07:15:00",
      "sort_order": 1
    }
  ],
  "created_at": "2026-05-16T10:00:00Z",
  "updated_at": "2026-05-16T10:00:00Z",
  "created_by": "system",
  "updated_by": "system"
}
```

### 4.3 Cấu trúc item trong request

```json
{
  "lessonTypeId": "019dc555-d60d-7607-b06c-baea94cdf4c9",
  "dayOfWeek": "SUNDAY",
  "startTime": "07:15:00",
  "sortOrder": 1
}
```

### 4.4 Cấu trúc response cho API `student/me`

```json
{
  "gradeId": 3,
  "gradeName": "K12",
  "expiredDate": "2026-08-08",
  "timetableTemplate": {
    "timetable_template_uuid": "019dc333-d60d-7607-b06c-baea94cdf4c9",
    "timetable_template_name": "K12-2026-DEFAULT",
    "grade": {
      "id": 3,
      "name": "K12"
    },
    "school_year": 2026,
    "apply_from": "2026-01-01",
    "active": true,
    "items": []
  }
}
```

Ý nghĩa:
- `gradeId`, `gradeName`, `expiredDate` lấy từ claim `grades` trong token
- `timetableTemplate` là template hiện hành tương ứng với grade đó
- nếu grade có trong token nhưng chưa có template hiện hành, `timetableTemplate = null`

## 5. Danh sách API

### 5.1 GET `/api/management/v1/timetable-templates`

#### Mục đích

Lấy toàn bộ danh sách `TimetableTemplate`.

#### Input format

Không có request body.

#### Output format

Response là mảng `ResTimetableTemplateDTO`.

#### Mô tả luồng

Nhận request -> truy vấn toàn bộ bảng `TIMETABLE_TEMPLATE` -> map từng template sang `ResTimetableTemplateDTO` -> sort `items` theo `sortOrder` -> trả kết quả

#### Exception có thể trả về

- Hiện tại API này không có validate nghiệp vụ riêng

---

### 5.2 GET `/api/management/v1/timetable-templates/{id}`

#### Mục đích

Lấy chi tiết một `TimetableTemplate` theo `UUID`.

#### Input format

Path variable:
- `id`: `UUID` của template

#### Output format

Response là một `ResTimetableTemplateDTO`.

#### Mô tả luồng

Nhận `timetableTemplateUuid` -> tìm template trong DB theo id -> map sang `ResTimetableTemplateDTO` -> sort `items` theo `sortOrder` -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Timetable template with id ... does not exist`

---

### 5.3 GET `/api/management/v1/timetable-templates/grade-id/{gradeId}`

#### Mục đích

Lấy `TimetableTemplate` hiện hành theo `gradeId`.

#### Input format

Path variable:
- `gradeId`: `Long`

Ví dụ:

```http
GET /api/management/v1/timetable-templates/grade-id/3
```

#### Output format

Response là một `ResTimetableTemplateDTO`.

#### Mô tả luồng

Nhận `gradeId` -> kiểm tra `Grade` có tồn tại không -> truy vấn template hiện hành của grade đó với điều kiện `active = true` và `applyFrom <= today` -> nếu có nhiều bản ghi hợp lệ thì lấy bản mới nhất -> map sang DTO -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Grade with id ... does not exist`
  - `Khong tim thay timetable template hien hanh cho gradeId ...`

#### Ghi chú cho frontend

- API này phù hợp cho màn hình quản lý muốn load nhanh lịch tuần chuẩn của một khối cụ thể

---

### 5.4 GET `/api/management/v1/timetable-templates/grade-name/{gradeName}`

#### Mục đích

Lấy `TimetableTemplate` hiện hành theo `gradeName`.

#### Input format

Path variable:
- `gradeName`: `String`

Ví dụ:

```http
GET /api/management/v1/timetable-templates/grade-name/K12
```

#### Output format

Response là một `ResTimetableTemplateDTO`.

#### Mô tả luồng

Nhận `gradeName` -> kiểm tra `Grade` có tồn tại theo tên không -> truy vấn template hiện hành của grade đó với điều kiện `active = true` và `applyFrom <= today` -> nếu có nhiều bản ghi hợp lệ thì lấy bản mới nhất -> map sang DTO -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Grade with name ... does not exist`
  - `Khong tim thay timetable template hien hanh cho gradeName ...`

#### Ghi chú cho frontend

- API này phù hợp nếu frontend đang thao tác theo tên khối (`K10`, `K11`, `K12`) thay vì `gradeId`

---

### 5.5 GET `/api/management/v1/timetable-templates/student/me`

#### Mục đích

Lấy template hiện hành cho từng grade mà học sinh hiện tại đang học.

#### Input format

Header:

```http
Authorization: Bearer <access_token>
```

Không có request body.

#### Output format

Response là mảng `ResStudentTimetableTemplateDTO`.

Ví dụ:

```json
{
  "statusCode": 200,
  "error": null,
  "message": "Lay timetable template hien hanh theo cac grade cua hoc sinh hien tai",
  "data": [
    {
      "gradeId": 3,
      "gradeName": "K12",
      "expiredDate": "2026-08-08",
      "timetableTemplate": {
        "timetable_template_uuid": "019dc333-d60d-7607-b06c-baea94cdf4c9",
        "timetable_template_name": "K12-2026-DEFAULT",
        "grade": {
          "id": 3,
          "name": "K12"
        },
        "school_year": 2026,
        "apply_from": "2026-01-01",
        "active": true,
        "items": []
      }
    }
  ]
}
```

#### Mô tả luồng

Nhận `access token` hiện tại -> dùng `SecurityUtil` đọc claim `grades` trong token -> với từng grade trong token, truy vấn template hiện hành tương ứng -> trả danh sách kết quả theo từng grade

#### Exception có thể trả về

- `401 Unauthorized`
  - không có `Authorization` header
  - token không hợp lệ hoặc hết hạn

#### Ghi chú cho frontend

- API này không tự đọc trực tiếp từ DB để xác định grade học sinh, mà đọc từ claim `grades` đã được encode trong token
- nếu frontend vừa đổi trạng thái period/grade của học sinh, nên refresh token hoặc gọi lại luồng auth phù hợp trước khi dùng API này để tránh dữ liệu trong token bị cũ

---

### 5.6 POST `/api/management/v1/timetable-templates`

#### Mục đích

Tạo mới một `TimetableTemplate`.

#### Input format

Request body:

```json
{
  "name": "K12-2026-DEFAULT",
  "gradeId": 3,
  "schoolYear": 2026,
  "applyFrom": "2026-01-01",
  "active": true,
  "items": [
    {
      "lessonTypeId": "019dc555-d60d-7607-b06c-baea94cdf4c9",
      "dayOfWeek": "SUNDAY",
      "startTime": "07:15:00",
      "sortOrder": 1
    },
    {
      "lessonTypeId": "019dc555-d60d-7607-b06c-baea94cdf4c9",
      "dayOfWeek": "MONDAY",
      "startTime": "17:45:00",
      "sortOrder": 2
    }
  ]
}
```

#### Validate input

- `name`: bắt buộc
- `gradeId`: bắt buộc
- `schoolYear`: bắt buộc
- `applyFrom`: bắt buộc
- `active`: không bắt buộc
- `items`: không bắt buộc

Nếu có `items`, mỗi item phải có:
- `lessonTypeId`: bắt buộc
- `dayOfWeek`: bắt buộc
- `startTime`: bắt buộc
- `sortOrder`: bắt buộc, `>= 1`

#### Output format

Response là một `ResTimetableTemplateDTO`.

#### Mô tả luồng

Tạo timetable template -> validate request body -> kiểm tra `gradeId` tồn tại -> tạo entity `TimetableTemplate` -> nếu có `items` thì lặp từng item, validate `lessonTypeId`, tạo `TimetableTemplateItem` -> gắn danh sách item vào template -> lưu xuống DB -> map sang `ResTimetableTemplateDTO` -> sort `items` theo `sortOrder` -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `Ten timetable template khong duoc de trong`
  - `gradeId khong duoc de trong`
  - `schoolYear khong duoc de trong`
  - `applyFrom khong duoc de trong`
  - trong từng item:
    - `lessonTypeId khong duoc de trong`
    - `dayOfWeek khong duoc de trong`
    - `startTime khong duoc de trong`
    - `sortOrder khong duoc de trong`
    - `sortOrder phai lon hon 0`
- `400/404` tùy global exception handler hiện tại
  - `Grade with id ... does not exist`
  - `Lesson type with id ... does not exist`

#### Ghi chú cho frontend

- Service hiện tại không chặn trùng slot
- tức là về mặt code hiện tại, frontend có thể gửi 2 item trùng hoàn toàn:
  - cùng `lessonTypeId`
  - cùng `dayOfWeek`
  - cùng `startTime`
- nếu muốn dữ liệu sạch, frontend nên tự chặn trùng trước ở UI

---

### 5.7 PUT `/api/management/v1/timetable-templates/{id}`

#### Mục đích

Cập nhật một `TimetableTemplate`.

#### Input format

Path variable:
- `id`: `UUID` của template

Request body:

```json
{
  "name": "K12-2026-DEFAULT-V2",
  "gradeId": 3,
  "schoolYear": 2026,
  "applyFrom": "2026-06-01",
  "active": true,
  "items": [
    {
      "lessonTypeId": "019dc555-d60d-7607-b06c-baea94cdf4c9",
      "dayOfWeek": "SUNDAY",
      "startTime": "07:15:00",
      "sortOrder": 1
    }
  ]
}
```

#### Validate input

- các field đều optional
- nếu có `items`, từng item phải validate như API create

#### Hành vi update quan trọng

- update là partial update cho các field chính
- riêng `items`:
  - nếu **không truyền** thì backend giữ nguyên item cũ
  - nếu **có truyền** thì backend:
    - xóa toàn bộ item cũ trong collection
    - tạo lại toàn bộ item mới từ request

#### Output format

Response là một `ResTimetableTemplateDTO`.

#### Mô tả luồng

Cập nhật timetable template -> tìm template hiện tại theo id -> update các field được truyền lên -> nếu đổi `gradeId` thì validate grade -> nếu có `items` thì clear toàn bộ collection item cũ và build lại toàn bộ item mới -> lưu DB -> map sang `ResTimetableTemplateDTO` -> sort `items` theo `sortOrder` -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - lỗi validate từng item
- `400/404` tùy global exception handler hiện tại
  - `Timetable template with id ... does not exist`
  - `Grade with id ... does not exist`
  - `Lesson type with id ... does not exist`

#### Ghi chú cho frontend

- nếu frontend chỉ sửa 1 item, nên load danh sách hiện tại, sửa trên client rồi gửi lại toàn bộ `items`

---

### 5.8 DELETE `/api/management/v1/timetable-templates/{id}`

#### Mục đích

Xóa một `TimetableTemplate`.

#### Input format

Path variable:
- `id`: `UUID` của template

#### Output format

HTTP status:
- `204 No Content`

Body:
- không có body

#### Mô tả luồng

Nhận `timetableTemplateUuid` -> tìm template trong DB -> kiểm tra có `Period` nào đang gắn template này không -> nếu đã có `Period` dùng template thì chặn xóa -> nếu chưa có thì xóa template -> trả `204 No Content`

#### Exception có thể trả về

- `400 Bad Request`
  - `Khong the xoa timetable template da duoc gan cho period`
- `400/404` tùy global exception handler hiện tại
  - `Timetable template with id ... does not exist`

## 6. Luồng liên quan sang module khác

### 6.1 Liên quan tới `Period`

`Period` có thể gắn `timetableTemplateId` để học sinh xem các khung giờ học có thể chọn trong tuần.

Luồng ngắn:
- tạo / cập nhật `Period`
- chọn `TimetableTemplate`
- `Period` lưu reference tới template này

### 6.2 Liên quan tới `StudyWeek` và `Lesson`

Đây là luồng quan trọng nhất của module này.

Khi tạo hoặc cập nhật `StudyWeek`, backend sẽ:
1. lấy tất cả `TimetableTemplate` có:
   - cùng `schoolYear`
   - `active = true`
   - `applyFrom <= week_start_date`
2. với mỗi `Grade`, chọn template mới nhất theo `applyFrom`
3. duyệt toàn bộ `items` trong template đó
4. tính `lessonDate` thực tế từ:
   - `StudyWeek`
   - `dayOfWeek`
5. tạo `Lesson` nếu chưa tồn tại

Kết quả:
- `TimetableTemplate` là nguồn sinh `Lesson`
- `Lesson` là snapshot thực tế, không tự động bị đổi ngược khi template bị sửa sau này

## 7. Luồng frontend đề xuất

### 7.1 Tạo template lịch tuần

1. Gọi `GET /api/management/v1/grades`
2. Gọi `GET /api/management/v1/lesson-types`
3. Người dùng chọn grade, năm học, ngày áp dụng
4. Thêm các item theo thứ, giờ, lesson type
5. Gửi `POST /api/management/v1/timetable-templates`

### 7.2 Cập nhật template lịch tuần

1. Gọi `GET /api/management/v1/timetable-templates/{id}`
2. Hiển thị danh sách item
3. Nếu sửa items, gửi lại toàn bộ danh sách mới
4. Gọi `PUT /api/management/v1/timetable-templates/{id}`

### 7.3 Màn hình học sinh xem lịch tuần theo grade đang học

1. Frontend giữ `access_token` hiện tại
2. Gọi `GET /api/management/v1/timetable-templates/student/me`
3. Nhận về danh sách grade mà học sinh đang học, kèm template hiện hành của từng grade
4. Hiển thị theo từng grade:
   - tên grade
   - ngày hết hạn học (`expiredDate`)
   - các slot học trong template hiện hành

## 8. Danh sách endpoint tóm tắt

| Method | Path | Mục đích |
|------|------|------|
| GET | `/api/management/v1/timetable-templates` | Lấy danh sách timetable template |
| GET | `/api/management/v1/timetable-templates/{id}` | Lấy chi tiết timetable template |
| GET | `/api/management/v1/timetable-templates/grade-id/{gradeId}` | Lấy template hiện hành theo grade id |
| GET | `/api/management/v1/timetable-templates/grade-name/{gradeName}` | Lấy template hiện hành theo grade name |
| GET | `/api/management/v1/timetable-templates/student/me` | Lấy template hiện hành theo các grade của học sinh hiện tại |
| POST | `/api/management/v1/timetable-templates` | Tạo timetable template |
| PUT | `/api/management/v1/timetable-templates/{id}` | Cập nhật timetable template |
| DELETE | `/api/management/v1/timetable-templates/{id}` | Xóa timetable template |
