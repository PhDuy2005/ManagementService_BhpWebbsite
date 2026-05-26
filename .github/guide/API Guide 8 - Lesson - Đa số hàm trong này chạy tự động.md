# API Guide 8 - Lesson - Đa số hàm trong này chạy tự động

## 1. Mục đích module

`Lesson` dùng để quản lý **buổi học thực tế**.

Theo nghiệp vụ hiện tại:
- `Lesson` là snapshot của tuần học thực tế
- mỗi lesson thuộc về:
  - một `StudyWeek`
  - một `LessonType`
  - một `Grade`
- lesson có:
  - `lessonDate`
  - `lessonStartTime`
  - `realLessonLength`
  - `employeeAssignments`

Lesson có thể xuất hiện theo 2 cách:
- được sinh tự động từ `StudyWeek` dựa trên `TimetableTemplate`
- được tạo hoặc cập nhật thủ công qua API module này

## 2. Ghi chú nghiệp vụ quan trọng

- `Lesson` không bị bind cứng để tự đổi theo `TimetableTemplate`
- `realLessonLength` là thời lượng thực tế của buổi học
- nếu lesson chưa diễn ra, `realLessonLength` có thể bằng `0`
- `Lesson` hiện có trạng thái nghiệp vụ:
  - `NOT_STARTED`
  - `IN_PROGRESS`
  - `COMPLETED`
- rule tự suy ra trạng thái:
  - `NOT_STARTED`: chưa có học sinh nào được điểm danh thành công
  - `IN_PROGRESS`: đã có ít nhất 1 học sinh được điểm danh thành công và `realLessonLength = 0`
  - `COMPLETED`: đã có ít nhất 1 học sinh được điểm danh thành công và `realLessonLength > 0`
- ngoài trạng thái tự suy ra, backend còn hỗ trợ `manualLessonStatus` để đổi trạng thái thủ công khi cần
- unique key hiện tại của `Lesson` là:
  - `studyWeekId`
  - `lessonTypeId`
  - `lessonDate`
  - `lessonStartTime`
  - `gradeId`
- `employeeAssignments` là danh sách nhân sự được phân công trước cho lesson
- `employeeAssignments` không phải `RecordAttendance`

## 3. Base path

`/api/v1/lessons`

## 4. Cấu trúc dữ liệu chính

### 4.1 `ResLessonDTO`

```json
{
  "lesson_uuid": "uuid",
  "study_week": {
    "week_uuid": "uuid",
    "week_number": 20,
    "school_year": 2026,
    "week_start_date": "2026-05-17",
    "week_end_date": "2026-05-23"
  },
  "lesson_type": {
    "lesson_type_uuid": "uuid",
    "lesson_type_name": "Đại số 12",
    "lesson_time": 195
  },
  "grade": {
    "id": 3,
    "name": "K12"
  },
  "lesson_date": "2026-05-17",
  "lesson_start_time": "07:15:00",
  "real_lesson_length": 0,
  "lesson_status": "IN_PROGRESS",
  "manual_lesson_status": null,
  "employee_assignments": [
    {
      "lesson_employee_assignment_uuid": "uuid",
      "user_uuid": "uuid",
      "full_name": "Tran Van B",
      "email": "ta1@example.com",
      "role_name": "TA",
      "created_at": "2026-05-25T10:00:00Z",
      "updated_at": null,
      "created_by": "system",
      "updated_by": null
    }
  ],
  "created_at": "2026-05-16T10:00:00Z",
  "updated_at": "2026-05-16T10:00:00Z",
  "created_by": "system",
  "updated_by": "system"
}
```

## 5. Danh sách API

### 5.1 GET `/api/v1/lessons`

Mục đích:
- Lấy toàn bộ danh sách `Lesson`

Input format:
- không có request body

Output format:
- mảng `ResLessonDTO`

Luồng ngắn:
- nhận request -> truy vấn toàn bộ `LESSON` -> map từng lesson sang DTO, gồm cả `study_week`, `lesson_type`, `grade`, `employee_assignments` -> trả kết quả

Exception có thể trả về:
- hiện tại không có validate nghiệp vụ riêng

### 5.2 GET `/api/v1/lessons/{id}`

Mục đích:
- Lấy chi tiết một `Lesson`

Input format:
- path variable `id`

Output format:
- `ResLessonDTO`

Luồng ngắn:
- nhận `id` -> tìm lesson -> map DTO -> trả kết quả

Exception có thể trả về:
- `Lesson with id ... does not exist`

### 5.3 POST `/api/v1/lessons`

Mục đích:
- Tạo thủ công một `Lesson`

Input format:

```json
{
  "studyWeekId": "uuid",
  "lessonTypeId": "uuid",
  "gradeId": 3,
  "lessonDate": "2026-05-17",
  "lessonStartTime": "07:15:00",
  "realLessonLength": 0
}
```

Output format:
- `ResLessonDTO`

Luồng ngắn:
- validate body -> kiểm tra trùng unique key -> resolve `StudyWeek`, `LessonType`, `Grade` -> tạo lesson -> lưu DB -> map DTO -> trả kết quả

Exception có thể trả về:
- `studyWeekId khong duoc de trong`
- `lessonTypeId khong duoc de trong`
- `gradeId khong duoc de trong`
- `lessonDate khong duoc de trong`
- `lessonStartTime khong duoc de trong`
- `realLessonLength khong duoc de trong`
- `realLessonLength khong duoc nho hon 0`
- `Lesson bi trung voi du lieu da ton tai`
- `Study week with id ... does not exist`
- `Lesson type with id ... does not exist`
- `Grade with id ... does not exist`

Ghi chú:
- nếu lesson chưa bắt đầu, nên gửi `realLessonLength = 0`
- API create tay này không tự sinh `employeeAssignments`

### 5.4 PUT `/api/v1/lessons/{id}`

Mục đích:
- Cập nhật một `Lesson`

Input format:
- path variable `id`
- request body partial update

Output format:
- `ResLessonDTO`

Luồng ngắn:
- tìm lesson hiện tại -> resolve dữ liệu sau update -> kiểm tra trùng unique key -> cập nhật entity -> lưu DB -> map DTO -> trả kết quả

Exception có thể trả về:
- `realLessonLength khong duoc nho hon 0`
- `Lesson bi trung voi du lieu da ton tai`
- `Lesson with id ... does not exist`
- `Study week with id ... does not exist`
- `Lesson type with id ... does not exist`
- `Grade with id ... does not exist`

Ghi chú:
- đây là partial update
- có thể dùng để cập nhật `realLessonLength` sau khi buổi học kết thúc
- API này không quản lý trực tiếp `employeeAssignments`

### 5.5 DELETE `/api/v1/lessons/{id}`

Mục đích:
- Xóa một `Lesson`

Input format:
- path variable `id`

Output format:
- `204 No Content`

Luồng ngắn:
- nhận `id` -> tìm lesson -> xóa toàn bộ `LessonEmployeeAssignment` của lesson đó -> xóa lesson -> trả `204`

Exception có thể trả về:
- `Lesson with id ... does not exist`
- ngoài ra có thể fail ở tầng persistence nếu lesson đã có dữ liệu vận hành như:
  - `Attendance`
  - `RecordAttendance`
  - `Penalty`

### 5.6 PUT `/api/v1/lessons/{id}/status`

Mục đích:
- Cập nhật trạng thái lesson thủ công

Input format:
- path variable `id`

```json
{
  "lessonStatus": "IN_PROGRESS"
}
```

Output format:
- `ResLessonDTO`

Luồng ngắn:
- nhận `id` -> tìm lesson -> cập nhật `manualLessonStatus` -> lưu DB -> trả lại lesson với:
  - `lesson_status`: trạng thái hiệu lực
  - `manual_lesson_status`: trạng thái đang override

Exception có thể trả về:
- `lessonStatus khong duoc de trong`
- `Lesson with id ... does not exist`

Ghi chú:
- nếu đã set `manualLessonStatus`, backend ưu tiên dùng trạng thái này làm `lesson_status`
- `has_occurred` hiện được suy ra từ `lesson_status != NOT_STARTED`

## 6. Luồng liên quan sang module khác

### 6.1 Liên quan tới `StudyWeek`

Phần lớn lesson trong hệ thống được sinh từ `StudyWeek`.

Luồng ngắn:
1. tạo `StudyWeek`
2. backend chọn `TimetableTemplate` hiệu lực
3. backend sinh `Lesson` cho từng slot trong tuần

### 6.2 Liên quan tới `Employee RA Template`

Khi `StudyWeek` sinh `Lesson`, backend còn:
1. dò `EmployeeRATemplate` gắn với `TimetableTemplate`
2. tìm item cùng:
   - `lessonType`
   - `dayOfWeek`
   - `startTime`
3. sinh `LessonEmployeeAssignment`

Nghĩa là:
- `employeeAssignments` trong response lesson là dữ liệu phân công tự động
- không phải `RecordAttendance`

### 6.3 Liên quan tới `Attendance`

`Attendance` của học sinh được ghi theo cặp:
- `Student + Lesson`

Từ một `Lesson`, frontend thường đi tiếp sang các API của module `Attendance`:
- `GET /api/v1/attendances/lesson/{lessonUuid}/attendance-candidates`
- `POST /api/v1/attendances`
- `POST /api/v1/attendances/bulk`

Ý nghĩa:
- `attendance-candidates` dùng để lấy nhanh danh sách học sinh còn period hợp lệ cho đúng lesson đó
- `POST /attendances` dùng khi điểm danh từng học sinh
- `POST /attendances/bulk` dùng khi nhập hoặc quét chuỗi SID để điểm danh nhiều học sinh cùng lúc

Quan hệ với trạng thái lesson:
- khi có attendance học sinh thành công đầu tiên:
  - lesson bắt đầu được xem là đã diễn ra
- nếu lúc đó `realLessonLength = 0`:
  - trạng thái tự suy ra là `IN_PROGRESS`
- nếu `realLessonLength > 0`:
  - trạng thái tự suy ra là `COMPLETED`

### 6.4 Liên quan tới `RecordAttendance`

`RecordAttendance` của non-student cũng gắn với `Lesson`.

Khác biệt:
- `employeeAssignments` = ai được phân công trước
- `recordAttendance` = ai đã tham gia thực tế và được chấm công

## 7. Gợi ý frontend

Luồng hợp lý:
1. lấy lesson list hoặc lesson detail
2. hiển thị `employeeAssignments`
3. nếu cần điểm danh nhanh học sinh, gọi:
   - `GET /api/v1/attendances/lesson/{lessonUuid}/attendance-candidates`
4. khi buổi học diễn ra, từ lesson đó tạo:
   - `Attendance` cho học sinh
   - `RecordAttendance` cho non-student
5. khi cần chỉnh trạng thái lesson bằng tay, gọi:
   - `PUT /api/v1/lessons/{id}/status`

## 8. Tóm tắt endpoint

| Method | Path | Mục đích |
|---|---|---|
| GET | `/api/v1/lessons` | Lấy danh sách lesson |
| GET | `/api/v1/lessons/{id}` | Lấy chi tiết lesson |
| POST | `/api/v1/lessons` | Tạo lesson |
| PUT | `/api/v1/lessons/{id}` | Cập nhật lesson |
| DELETE | `/api/v1/lessons/{id}` | Xóa lesson |
| PUT | `/api/v1/lessons/{id}/status` | Cập nhật trạng thái lesson thủ công |
