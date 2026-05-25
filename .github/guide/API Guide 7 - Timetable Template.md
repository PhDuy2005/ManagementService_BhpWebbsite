# API Guide 7 - Timetable Template

## 1. Mục đích module

`TimetableTemplate` dùng để quản lý **lịch học tuần mẫu** cho từng `Grade`.

Nó trả lời câu hỏi:
- trong một tuần, khối này có những ca học nào
- mỗi ca thuộc `LessonType` nào
- rơi vào thứ mấy, mấy giờ

Theo nghiệp vụ hiện tại:
- `TimetableTemplate` không phải `Lesson` thực tế
- `StudyWeek` dùng `TimetableTemplate` để sinh `Lesson`
- nếu template này có `EmployeeRATemplate` đi kèm, backend còn sinh thêm `LessonEmployeeAssignment`

## 2. Ghi chú nghiệp vụ quan trọng

- Mỗi template gắn với:
  - `grade`
  - `schoolYear`
  - `applyFrom`
  - `active`
- Mỗi item trong template mô tả:
  - `lessonTypeId`
  - `dayOfWeek`
  - `startTime`
  - `sortOrder`
- Sửa `TimetableTemplate` không làm đổi ngược các `Lesson` đã sinh trước đó.
- Nếu update có gửi `items`, backend thay toàn bộ danh sách item cũ.
- Không được xóa `TimetableTemplate` nếu đã có `Period` dùng template đó.
- Mỗi `TimetableTemplate` hiện có tối đa `1 EmployeeRATemplate`.

### 2.1 Template hiện hành là gì

Các API lấy template theo grade hoặc theo học sinh đang dùng khái niệm `template hiện hành`.

Backend hiểu `template hiện hành` là:
- `active = true`
- `applyFrom <= ngày hiện tại`
- nếu có nhiều template hợp lệ cùng grade:
  - ưu tiên `applyFrom` mới nhất
  - nếu vẫn trùng thì ưu tiên `schoolYear` lớn hơn

## 3. Base path

`/api/v1/timetable-templates`

## 4. Cấu trúc dữ liệu chính

### 4.1 `ResTimetableTemplateDTO`

```json
{
  "timetable_template_uuid": "uuid",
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
      "timetable_template_item_uuid": "uuid",
      "lesson_type_uuid": "uuid",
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

### 4.2 Item trong request

```json
{
  "lessonTypeId": "uuid",
  "dayOfWeek": "SUNDAY",
  "startTime": "07:15:00",
  "sortOrder": 1
}
```

### 4.3 Response của API `student/me`

```json
{
  "gradeId": 3,
  "gradeName": "K12",
  "expiredDate": "2026-08-08",
  "timetableTemplate": {
    "timetable_template_uuid": "uuid",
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

## 5. Danh sách API

### 5.1 GET `/api/v1/timetable-templates`

Mục đích:
- Lấy toàn bộ `TimetableTemplate`

Input format:
- không có request body

Output format:
- mảng `ResTimetableTemplateDTO`

Luồng ngắn:
- nhận request -> truy vấn toàn bộ template -> map DTO -> sort `items` theo `sortOrder` -> trả kết quả

Exception có thể trả về:
- hiện tại không có validate nghiệp vụ riêng

### 5.2 GET `/api/v1/timetable-templates/{id}`

Mục đích:
- Lấy chi tiết một template theo `UUID`

Input format:
- path variable `id`

Output format:
- `ResTimetableTemplateDTO`

Luồng ngắn:
- nhận `id` -> tìm template -> map DTO -> trả kết quả

Exception có thể trả về:
- `Timetable template with id ... does not exist`

### 5.3 GET `/api/v1/timetable-templates/grade-id/{gradeId}`

Mục đích:
- Lấy template hiện hành theo `gradeId`

Input format:
- path variable `gradeId`

Output format:
- `ResTimetableTemplateDTO`

Luồng ngắn:
- kiểm tra `Grade` tồn tại -> tìm template hiện hành của grade đó -> map DTO -> trả kết quả

Exception có thể trả về:
- `Grade with id ... does not exist`
- `Khong tim thay timetable template hien hanh cho gradeId ...`

### 5.4 GET `/api/v1/timetable-templates/grade-name/{gradeName}`

Mục đích:
- Lấy template hiện hành theo `gradeName`

Input format:
- path variable `gradeName`

Output format:
- `ResTimetableTemplateDTO`

Luồng ngắn:
- kiểm tra `Grade` tồn tại theo tên -> tìm template hiện hành -> map DTO -> trả kết quả

Exception có thể trả về:
- `Grade with name ... does not exist`
- `Khong tim thay timetable template hien hanh cho gradeName ...`

### 5.5 GET `/api/v1/timetable-templates/student/me`

Mục đích:
- Lấy template hiện hành theo từng grade mà học sinh hiện đang học

Input format:
- header `Authorization: Bearer <access_token>`

Output format:
- mảng object gồm:
  - `gradeId`
  - `gradeName`
  - `expiredDate`
  - `timetableTemplate`

Luồng ngắn:
- đọc claim `grades` từ token qua `SecurityUtil` -> với từng grade trong token, tìm template hiện hành -> trả danh sách kết quả

Exception có thể trả về:
- `401 Unauthorized`

Ghi chú:
- nếu token vừa thay đổi do period/grade thay đổi, frontend nên refresh token trước khi gọi API này

### 5.6 POST `/api/v1/timetable-templates`

Mục đích:
- Tạo mới một `TimetableTemplate`

Input format:

```json
{
  "name": "K12-2026-DEFAULT",
  "gradeId": 3,
  "schoolYear": 2026,
  "applyFrom": "2026-01-01",
  "active": true,
  "items": [
    {
      "lessonTypeId": "uuid",
      "dayOfWeek": "SUNDAY",
      "startTime": "07:15:00",
      "sortOrder": 1
    }
  ]
}
```

Output format:
- `ResTimetableTemplateDTO`

Luồng ngắn:
- validate body -> kiểm tra `gradeId` -> tạo template -> nếu có `items` thì validate từng `lessonTypeId` rồi tạo item -> lưu DB -> map DTO -> trả kết quả

Exception có thể trả về:
- `Ten timetable template khong duoc de trong`
- `gradeId khong duoc de trong`
- `schoolYear khong duoc de trong`
- `applyFrom khong duoc de trong`
- `Lesson type with id ... does not exist`
- `Grade with id ... does not exist`

### 5.7 PUT `/api/v1/timetable-templates/{id}`

Mục đích:
- Cập nhật một `TimetableTemplate`

Input format:
- path variable `id`
- request body partial update

Output format:
- `ResTimetableTemplateDTO`

Luồng ngắn:
- tìm template hiện tại -> update các field được gửi lên -> nếu đổi `gradeId` thì validate grade -> nếu có `items` thì xóa collection cũ và build lại toàn bộ -> lưu DB -> map DTO -> trả kết quả

Exception có thể trả về:
- `Timetable template with id ... does not exist`
- `Grade with id ... does not exist`
- `Lesson type with id ... does not exist`

Ghi chú:
- nếu template này đã có `EmployeeRATemplate`, frontend nên rà lại phần phân công nhân sự sau khi đổi slot

### 5.8 DELETE `/api/v1/timetable-templates/{id}`

Mục đích:
- Xóa một `TimetableTemplate`

Input format:
- path variable `id`

Output format:
- `204 No Content`

Luồng ngắn:
- tìm template -> kiểm tra có `Period` nào đang dùng không -> nếu có thì chặn xóa -> nếu không thì xóa

Exception có thể trả về:
- `Timetable template with id ... does not exist`
- `Khong the xoa timetable template da duoc gan cho period`

## 6. Liên quan tới module khác

### 6.1 Liên quan tới `Period`

`Period` có thể gắn `timetableTemplateId` để học sinh xem lịch tuần mẫu mà mình được phép học.

### 6.2 Liên quan tới `StudyWeek` và `Lesson`

Khi tạo hoặc cập nhật `StudyWeek`, backend sẽ:
1. chọn `TimetableTemplate` hiệu lực theo `grade + schoolYear`
2. duyệt toàn bộ `items`
3. tính `lessonDate` thực tế theo `dayOfWeek`
4. tạo `Lesson`

`Lesson` là snapshot thực tế, không tự động bị sửa ngược khi template thay đổi sau này.

### 6.3 Liên quan tới `Employee RA Template`

Nếu `TimetableTemplate` có `EmployeeRATemplate`, khi `StudyWeek` sinh `Lesson`, backend sẽ:
1. dò template nhân sự gắn với timetable template
2. tìm item có cùng:
   - `lessonType`
   - `dayOfWeek`
   - `startTime`
3. sinh `LessonEmployeeAssignment`

Nói ngắn:
- `TimetableTemplate` định nghĩa slot học
- `EmployeeRATemplate` định nghĩa ai phụ trách slot đó

## 7. Gợi ý frontend

Luồng hợp lý:
1. tạo `TimetableTemplate`
2. nếu cần phân công nhân sự mẫu, tạo tiếp `EmployeeRATemplate` cho template đó
3. khi tạo `StudyWeek`, không cần gọi thêm gì để sinh lesson hoặc assignment

## 8. Tóm tắt endpoint

| Method | Path | Mục đích |
|---|---|---|
| GET | `/api/v1/timetable-templates` | Lấy danh sách template |
| GET | `/api/v1/timetable-templates/{id}` | Lấy chi tiết template |
| GET | `/api/v1/timetable-templates/grade-id/{gradeId}` | Lấy template hiện hành theo grade id |
| GET | `/api/v1/timetable-templates/grade-name/{gradeName}` | Lấy template hiện hành theo grade name |
| GET | `/api/v1/timetable-templates/student/me` | Lấy template hiện hành theo grade của học sinh hiện tại |
| POST | `/api/v1/timetable-templates` | Tạo template |
| PUT | `/api/v1/timetable-templates/{id}` | Cập nhật template |
| DELETE | `/api/v1/timetable-templates/{id}` | Xóa template |
