# API Guide 11 - Attendance

## 1. Mục đích module

Module `Attendance` phục vụ điểm danh học sinh theo từng `Lesson`.

Theo nghiệp vụ hiện tại:
- `Attendance` được ghi theo cặp:
  - `Student`
  - `Lesson`
- mỗi học sinh chỉ được điểm danh một lần cho cùng một lesson
- trong mỗi tuần, học sinh phải đi ít nhất 1 buổi cho mỗi `LessonType` bắt buộc
- hệ thống không cấm học sinh đi nhiều buổi cùng một `LessonType` trong cùng một tuần

## 2. Ghi chú nghiệp vụ quan trọng

- `Attendance` chỉ áp dụng cho `Student`
- khi tạo hoặc cập nhật attendance, backend kiểm tra:
  - học sinh tồn tại
  - lesson tồn tại
  - học sinh chưa bị điểm danh trùng cho lesson đó
  - học sinh có `Period` hợp lệ cho lesson đó trong tuần tương ứng
- `Period` hợp lệ ở đây có nghĩa:
  - cùng `schoolYear`
  - cùng `grade` với lesson
  - `weekNumber` của lesson nằm trong khoảng tuần active của period
  - `LessonType` của lesson được phép theo `Period`

Rule “được phép theo Period”:
- ưu tiên lấy từ `PeriodSetting.lessonTypeConfigs`
- nếu period không có `PeriodSetting.lessonTypeConfigs`, thì fallback sang `TimetableTemplate.items`

## 3. Ghi chú chung cho frontend

- Base path của module: `/api/management/v1/attendances`
- Response thành công được bọc theo `RestResponse`
- Module này hiện có:
  - CRUD attendance
  - thống kê theo từng tuần của 1 học sinh
  - thống kê theo khoảng tuần của 1 học sinh
  - thống kê theo tuần cho toàn bộ học sinh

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

### 5.1 Cấu trúc `ResAttendanceDTO`

```json
{
  "attendance_uuid": "019dd111-d60d-7607-b06c-baea94cdf4c9",
  "attendance_time": "2026-05-16T18:00:00",
  "student": {
    "user_uuid": "019dbfff-d60d-7607-b06c-baea94cdf4c9",
    "student_id": "10013",
    "user_fullname": "Nguyen Van A"
  },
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
  "previous_same_week_lesson_type_attendance": {
    "attendance_uuid": "019dd000-d60d-7607-b06c-baea94cdf4c9",
    "lesson_uuid": "019dc998-d60d-7607-b06c-baea94cdf4c9",
    "attendance_time": "2026-05-15T18:00:00",
    "lesson_date": "2026-05-14",
    "lesson_start_time": "17:45:00"
  },
  "created_at": "2026-05-16T18:00:00Z",
  "updated_at": "2026-05-16T18:00:00Z",
  "created_by": "system",
  "updated_by": "system"
}
```

### 5.2 Cấu trúc `ResAttendanceWeeklySummaryDTO`

```json
{
  "user_uuid": "019dbfff-d60d-7607-b06c-baea94cdf4c9",
  "student_id": "10013",
  "user_fullname": "Nguyen Van A",
  "week_uuid": "019dc888-d60d-7607-b06c-baea94cdf4c9",
  "week_number": 20,
  "school_year": 2026,
  "week_start_date": "2026-05-17",
  "week_end_date": "2026-05-23",
  "total_required_lesson_types": 2,
  "attended_lesson_types": 1,
  "absent_lesson_types": 1,
  "lesson_type_summaries": [
    {
      "lesson_type_uuid": "019dc555-d60d-7607-b06c-baea94cdf4c9",
      "lesson_type_name": "Đại số 12",
      "required_minimum": 1,
      "attendance_count": 2,
      "attended": true,
      "attendance_records": [
        {
          "attendance_uuid": "019dd111-d60d-7607-b06c-baea94cdf4c9",
          "lesson_uuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
          "attendance_time": "2026-05-16T18:00:00",
          "lesson_date": "2026-05-17",
          "lesson_start_time": "07:15:00"
        }
      ]
    }
  ]
}
```

## 6. Danh sách API

### 6.1 GET `/api/management/v1/attendances`

#### Mục đích
Lấy toàn bộ danh sách `Attendance`.

#### Input format

Không có request body.

#### Output format

Response là mảng `ResAttendanceDTO`.

#### Mô tả luồng

Nhận request -> truy vấn toàn bộ bảng `ATTENDANCE` -> map từng bản ghi sang `ResAttendanceDTO` -> với mỗi record, tìm thêm attendance gần nhất trước đó trong cùng `{studyWeek, lessonType}` nếu có -> trả kết quả

#### Exception có thể trả về

- Hiện tại API này không có validate nghiệp vụ riêng

---

### 6.2 GET `/api/management/v1/attendances/{id}`

#### Mục đích
Lấy chi tiết một `Attendance` theo `UUID`.

#### Input format

Path variable:
- `id`: `UUID` của attendance

#### Output format

Response là một `ResAttendanceDTO`.

#### Mô tả luồng

Nhận `attendanceUuid` -> tìm attendance trong DB theo id -> map sang `ResAttendanceDTO` -> tìm thêm attendance trước đó trong cùng `{studyWeek, lessonType}` nếu có -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Attendance with id ... does not exist`

---

### 6.3 POST `/api/management/v1/attendances`

#### Mục đích
Tạo mới một `Attendance` cho học sinh.

#### Input format

Request body:

```json
{
  "userUuid": "019dbfff-d60d-7607-b06c-baea94cdf4c9",
  "lessonUuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
  "attendanceTime": "2026-05-16T18:00:00"
}
```

`attendanceTime` là optional. Nếu không truyền:
- backend tự gán `LocalDateTime.now()`

#### Validate input

- `userUuid`: bắt buộc
- `lessonUuid`: bắt buộc

#### Validate nghiệp vụ khi tạo

Backend kiểm tra:
- học sinh tồn tại
- lesson tồn tại
- học sinh chưa có attendance cho lesson đó
- học sinh có `Period` hợp lệ cho lesson đó

#### Output format

Response là một `ResAttendanceDTO`.

#### Mô tả luồng

Tạo attendance -> validate request body -> tìm `Student` theo `userUuid` -> tìm `Lesson` theo `lessonUuid` -> kiểm tra trùng attendance theo cặp `student + lesson` -> kiểm tra học sinh có period hợp lệ cho lesson trong week tương ứng không -> nếu không truyền `attendanceTime` thì dùng thời gian hiện tại -> lưu attendance xuống DB -> dựng response kèm `previous_same_week_lesson_type_attendance` nếu có -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `userUuid khong duoc de trong`
  - `lessonUuid khong duoc de trong`
  - `Hoc sinh da duoc diem danh cho lesson nay`
  - `Hoc sinh khong co period hop le cho lesson nay trong study week tuong ung`
- `400/404` tùy global exception handler hiện tại
  - `Student with user_uuid ... does not exist`
  - `Lesson with id ... does not exist`

#### Ghi chú nghiệp vụ quan trọng

- Hệ thống không cấm học sinh đi 2 buổi cùng một `LessonType` trong cùng tuần
- Nhưng khi tạo attendance, response sẽ trả thêm thông tin attendance trước đó trong cùng `{studyWeek, lessonType}` nếu có

---

### 6.4 PUT `/api/management/v1/attendances/{id}`

#### Mục đích
Cập nhật một `Attendance`.

#### Input format

Path variable:
- `id`: `UUID` của attendance

Request body:

```json
{
  "userUuid": "019dbfff-d60d-7607-b06c-baea94cdf4c9",
  "lessonUuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
  "attendanceTime": "2026-05-16T18:30:00"
}
```

#### Validate input

- tất cả field đều optional

#### Validate nghiệp vụ khi update

Backend sẽ:
- resolve student mới nếu có `userUuid`
- resolve lesson mới nếu có `lessonUuid`
- nếu đổi student hoặc lesson thì kiểm tra lại trùng attendance
- kiểm tra lại period hợp lệ theo lesson mới

#### Output format

Response là một `ResAttendanceDTO`.

#### Mô tả luồng

Cập nhật attendance -> tìm attendance hiện tại theo id -> xác định student, lesson, attendanceTime sau update -> kiểm tra trùng attendance theo `student + lesson` -> kiểm tra business attendance với lesson mới -> cập nhật bản ghi -> lưu DB -> dựng response kèm `previous_same_week_lesson_type_attendance` nếu có -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `Hoc sinh da duoc diem danh cho lesson nay`
  - `Hoc sinh khong co period hop le cho lesson nay trong study week tuong ung`
- `400/404` tùy global exception handler hiện tại
  - `Attendance with id ... does not exist`
  - `Student with user_uuid ... does not exist`
  - `Lesson with id ... does not exist`

---

### 6.5 DELETE `/api/management/v1/attendances/{id}`

#### Mục đích
Xóa một `Attendance`.

#### Input format

Path variable:
- `id`: `UUID` của attendance

#### Output format

HTTP status:
- `204 No Content`

Body:
- không có body

#### Mô tả luồng

Nhận `attendanceUuid` -> tìm attendance trong DB theo id -> xóa attendance -> trả `204 No Content`

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Attendance with id ... does not exist`

---

### 6.6 GET `/api/management/v1/attendances/student/{userUuid}/weekly-summary`

#### Mục đích
Thống kê đi học / nghỉ học của học sinh theo từng tuần.

#### Input format

Path variable:
- `userUuid`: `UUID` của học sinh

Query params:
- `schoolYear`: bắt buộc
- `weekNumber`: không bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/student/019dbfff-d60d-7607-b06c-baea94cdf4c9/weekly-summary?schoolYear=2026
```

Hoặc:

```http
GET /api/management/v1/attendances/student/019dbfff-d60d-7607-b06c-baea94cdf4c9/weekly-summary?schoolYear=2026&weekNumber=20
```

#### Output format

Response là mảng `ResAttendanceWeeklySummaryDTO`.

#### Ý nghĩa kết quả

Với mỗi tuần:
- `totalRequiredLessonTypes`: tổng số `LessonType` bắt buộc trong tuần
- `attendedLessonTypes`: số `LessonType` đã có ít nhất 1 attendance
- `absentLessonTypes`: số `LessonType` còn thiếu attendance

#### Mô tả luồng

Thống kê tuần -> tìm học sinh theo `userUuid` -> lấy toàn bộ attendance của học sinh trong `schoolYear` -> xác định các `StudyWeek` cần thống kê -> với từng tuần, backend xác định danh sách `LessonType` bắt buộc từ `Period` active của học sinh -> nhóm attendance trong tuần theo `LessonType` -> đánh dấu `attended / absent` cho từng loại -> trả danh sách summary

#### Rule xác định `LessonType` bắt buộc

Backend ưu tiên:
1. lấy từ `PeriodSetting.lessonTypeConfigs`
2. nếu period không có `lessonTypeConfigs`, fallback sang `TimetableTemplate.items`

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Student with user_uuid ... does not exist`

#### Ghi chú cho frontend

- Nếu không truyền `weekNumber`, backend trả summary cho toàn bộ các tuần trong `schoolYear` mà học sinh có `LessonType` bắt buộc
- Nếu một tuần không có `LessonType` bắt buộc nào từ period active, tuần đó sẽ không xuất hiện trong kết quả
- Đây là endpoint cũ theo kiểu path variable
- Để đồng nhất theo kiểu endpoint báo cáo / filter, nên ưu tiên dùng endpoint mới ở mục `6.7`

---

### 6.7 GET `/api/management/v1/attendances/weekly-summary/student?studentUuid=...&schoolYear=...`

#### Mục đích
Thống kê đi học / nghỉ học của một học sinh theo từng tuần bằng `request param`.

#### Input format

Query params:
- `studentUuid`: bắt buộc
- `schoolYear`: bắt buộc
- `weekNumber`: không bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/weekly-summary/student?studentUuid=019dbfff-d60d-7607-b06c-baea94cdf4c9&schoolYear=2026
```

Hoặc:

```http
GET /api/management/v1/attendances/weekly-summary/student?studentUuid=019dbfff-d60d-7607-b06c-baea94cdf4c9&schoolYear=2026&weekNumber=20
```

#### Output format

Response giống hệt mục `6.6`, vẫn là mảng `ResAttendanceWeeklySummaryDTO`.

#### Mô tả luồng

Thống kê tuần -> nhận `studentUuid` và `schoolYear` từ query params -> gọi cùng service summary đang dùng cho endpoint cũ -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Student with user_uuid ... does not exist`

#### Ghi chú cho frontend

- Đây là endpoint nên ưu tiên dùng nếu frontend đang làm màn hình báo cáo / filter
- `studentUuid` ở đây chính là `user_uuid` của học sinh

---

### 6.8 GET `/api/management/v1/attendances/student/{userUuid}/weekly-summary/range`

#### Mục đích
Thống kê đi học / nghỉ học của học sinh theo khoảng tuần.

#### Input format

Path variable:
- `userUuid`: `UUID` của học sinh

Query params:
- `schoolYear`: bắt buộc
- `fromWeekNumber`: bắt buộc
- `toWeekNumber`: bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/student/019dbfff-d60d-7607-b06c-baea94cdf4c9/weekly-summary/range?schoolYear=2026&fromWeekNumber=20&toWeekNumber=24
```

#### Output format

Response là mảng `ResAttendanceWeeklySummaryDTO`, mỗi phần tử ứng với một tuần trong khoảng.

#### Mô tả luồng

Thống kê week range -> tìm học sinh theo `userUuid` -> lấy attendance của học sinh trong `schoolYear` -> validate `fromWeekNumber <= toWeekNumber` -> lọc các `StudyWeek` nằm trong range -> với từng tuần, build summary giống API weekly summary -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `fromWeekNumber khong duoc lon hon toWeekNumber`
- `400/404` tùy global exception handler hiện tại
  - `Student with user_uuid ... does not exist`

#### Ghi chú cho frontend

- Đây là endpoint cũ theo kiểu path variable
- Để đồng nhất theo kiểu endpoint báo cáo / filter, nên ưu tiên dùng endpoint mới ở mục `6.9`

---

### 6.9 GET `/api/management/v1/attendances/weekly-summary/student/range?studentUuid=...&schoolYear=...&fromWeekNumber=...&toWeekNumber=...`

#### Mục đích
Thống kê đi học / nghỉ học của một học sinh theo khoảng tuần bằng `request param`.

#### Input format

Query params:
- `studentUuid`: bắt buộc
- `schoolYear`: bắt buộc
- `fromWeekNumber`: bắt buộc
- `toWeekNumber`: bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/weekly-summary/student/range?studentUuid=019dbfff-d60d-7607-b06c-baea94cdf4c9&schoolYear=2026&fromWeekNumber=20&toWeekNumber=24
```

#### Output format

Response giống hệt mục `6.8`, vẫn là mảng `ResAttendanceWeeklySummaryDTO`.

#### Mô tả luồng

Thống kê week range -> nhận `studentUuid`, `schoolYear`, `fromWeekNumber`, `toWeekNumber` từ query params -> gọi cùng service summary range đang dùng cho endpoint cũ -> trả kết quả

#### Exception có thể trả về

- `400 Bad Request`
  - `fromWeekNumber khong duoc lon hon toWeekNumber`
- `400/404` tùy global exception handler hiện tại
  - `Student with user_uuid ... does not exist`

---

### 6.10 GET `/api/management/v1/attendances/weekly-summary`

#### Mục đích
Thống kê nghỉ học / đi học trong một tuần của toàn bộ học sinh.

#### Input format

Query params:
- `schoolYear`: bắt buộc
- `weekNumber`: bắt buộc
- `gradeId`: không bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/weekly-summary?schoolYear=2026&weekNumber=20
```

Hoặc:

```http
GET /api/management/v1/attendances/weekly-summary?schoolYear=2026&weekNumber=20&gradeId=3
```

#### Output format

Response là mảng `ResAttendanceWeeklySummaryDTO`, mỗi phần tử ứng với một học sinh.

Ví dụ rút gọn:

```json
{
  "statusCode": 200,
  "error": null,
  "message": "Thong ke nghi hoc trong tuan cua tat ca hoc sinh",
  "data": [
    {
      "user_uuid": "019dbfff-d60d-7607-b06c-baea94cdf4c9",
      "student_id": "10013",
      "user_fullname": "Nguyen Van A",
      "week_uuid": "019dc888-d60d-7607-b06c-baea94cdf4c9",
      "week_number": 20,
      "school_year": 2026,
      "total_required_lesson_types": 2,
      "attended_lesson_types": 1,
      "absent_lesson_types": 1,
      "lesson_type_summaries": []
    }
  ]
}
```

#### Mô tả luồng

Thống kê tuần cho toàn bộ học sinh -> tìm `StudyWeek` theo `{weekNumber, schoolYear}` -> lấy attendance của cả năm học -> nếu có `gradeId` thì lọc các học sinh đang thuộc grade đó -> với từng học sinh, build weekly summary theo cùng rule đang dùng cho summary cá nhân -> trả danh sách summary

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Study week with weekNumber ... and schoolYear ... does not exist`

#### Ghi chú cho frontend

- API này trả cả những học sinh không có `LessonType` bắt buộc trong tuần đó
- Với các học sinh đó, summary sẽ có:
  - `totalRequiredLessonTypes = 0`
  - `attendedLessonTypes = 0`
  - `absentLessonTypes = 0`
- Nếu frontend chỉ muốn xem danh sách học sinh có phát sinh nghĩa vụ học trong tuần, nên tự lọc:
  - `totalRequiredLessonTypes > 0`
- Nếu có `gradeId`, frontend sẽ chỉ nhận các học sinh đang thuộc grade đó

---

### 6.11 GET `/api/management/v1/attendances/weekly-summary/absent`

#### Mục đích
Chỉ lấy danh sách học sinh đang vắng ít nhất một `LessonType` trong tuần.

#### Input format

Query params:
- `schoolYear`: bắt buộc
- `weekNumber`: bắt buộc
- `gradeId`: không bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/weekly-summary/absent?schoolYear=2026&weekNumber=20
```

Hoặc:

```http
GET /api/management/v1/attendances/weekly-summary/absent?schoolYear=2026&weekNumber=20&gradeId=3
```

#### Output format

Response là mảng `ResAttendanceWeeklySummaryDTO`, nhưng chỉ gồm những học sinh có:
- `absentLessonTypes > 0`

#### Mô tả luồng

Thống kê vắng trong tuần -> build weekly summary cho toàn bộ học sinh theo cùng logic của endpoint `/weekly-summary` -> lọc lại chỉ giữ các học sinh có `absentLessonTypes > 0` -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Study week with weekNumber ... and schoolYear ... does not exist`

#### Ghi chú cho frontend

- Đây là endpoint phù hợp để export hoặc render nhanh danh sách học sinh đang thiếu attendance trong tuần
- Nếu truyền `gradeId`, danh sách xuất ra chỉ gồm học sinh thuộc grade đó

---

### 6.12 GET `/api/management/v1/attendances/weekly-lesson-summary`

#### Mục đích
Thống kê lesson trong tuần, nhóm theo `LessonType`.

#### Input format

Query params:
- `schoolYear`: bắt buộc
- `weekNumber`: bắt buộc
- `gradeId`: không bắt buộc

Ví dụ:

```http
GET /api/management/v1/attendances/weekly-lesson-summary?schoolYear=2026&weekNumber=20
```

Hoặc:

```http
GET /api/management/v1/attendances/weekly-lesson-summary?schoolYear=2026&weekNumber=20&gradeId=3
```

#### Output format

Response trả về object có cấu trúc:

```json
{
  "statusCode": 200,
  "error": null,
  "message": "Thong ke lesson trong tuan nhom theo lesson type",
  "data": {
    "week_uuid": "019dc888-d60d-7607-b06c-baea94cdf4c9",
    "week_number": 20,
    "school_year": 2026,
    "lesson_type_groups": [
      {
        "lesson_type_uuid": "019dc555-d60d-7607-b06c-baea94cdf4c9",
        "lesson_type_name": "Đại số 12",
        "lessons": [
          {
            "lesson_uuid": "019dc999-d60d-7607-b06c-baea94cdf4c9",
            "lesson_date": "2026-05-17",
            "lesson_start_time": "07:15:00",
            "student_attendance_count": 12
          }
        ]
      }
    ]
  }
}
```

#### Ý nghĩa kết quả

- `lesson_type_groups`: nhóm theo `LessonType`
- trong mỗi nhóm:
  - `lessons` là danh sách các lesson thuộc loại đó trong tuần
- với mỗi lesson chỉ trả:
  - thời gian
  - số học sinh đã được điểm danh vào lesson đó

#### Mô tả luồng

Thống kê lesson trong tuần -> tìm `StudyWeek` theo `{weekNumber, schoolYear}` -> lấy toàn bộ `Lesson` thuộc tuần đó -> nếu có `gradeId` thì lọc theo grade -> nhóm lesson theo `LessonType` -> với từng lesson, đếm số attendance theo `lesson_uuid` -> dựng response nhóm -> trả kết quả

#### Exception có thể trả về

- `400/404` tùy global exception handler hiện tại
  - `Study week with weekNumber ... and schoolYear ... does not exist`

#### Ghi chú cho frontend

- API này phù hợp cho màn hình vận hành kiểu:
  - trong tuần này có các buổi nào
  - mỗi buổi hiện có bao nhiêu học sinh tham gia
- Nếu muốn xem chi tiết danh sách học sinh của từng lesson, frontend cần gọi thêm API khác ở module `Attendance`

## 7. Giải thích rule attendance của học sinh

Đây là phần frontend rất dễ hiểu sai.

### 7.1 Không phải đi đủ mọi lesson

Ví dụ:
- tuần đó có 4 lesson `Đại số 12`
- tuần đó có 4 lesson `Hình học`

Học sinh không bắt buộc phải đi đủ cả 8 lesson.

### 7.2 Rule đúng hiện tại

Học sinh cần đi:
- ít nhất 1 lesson của `Đại số 12`
- ít nhất 1 lesson của `Hình học`

Tức là rule attendance được tính theo:
- `LessonType`
- trên phạm vi từng tuần

### 7.3 Học nhiều hơn vẫn hợp lệ

Nếu học sinh đi:
- 2 buổi `Đại số 12`
- 1 buổi `Hình học`

thì vẫn hợp lệ.

`attendance_count` trong summary cho biết số lần attendance thực tế của `LessonType` đó trong tuần.

## 8. Luồng frontend đề xuất

### 8.1 Điểm danh thủ công theo lesson

1. Chọn học sinh
2. Chọn lesson
3. Gửi `POST /api/management/v1/attendances`
4. Dùng field `previous_same_week_lesson_type_attendance` để cảnh báo người dùng nếu học sinh đã từng được điểm danh trước đó trong cùng `{studyWeek, lessonType}`

### 8.2 Xem thống kê tuần của một học sinh

1. Ưu tiên gọi `GET /api/management/v1/attendances/weekly-summary/student?studentUuid=...&schoolYear=...`
2. Hoặc truyền `weekNumber` nếu chỉ cần 1 tuần
3. Hiển thị:
   - số loại nội dung bắt buộc
   - số loại đã đi
   - số loại còn thiếu
   - danh sách record attendance theo từng `LessonType`

### 8.3 Xem thống kê theo khoảng tuần

1. Ưu tiên gọi `GET /api/management/v1/attendances/weekly-summary/student/range?...`
2. Dùng để render báo cáo theo chuỗi tuần

### 8.4 Xem thống kê tuần của toàn bộ học sinh

1. Gọi `GET /api/management/v1/attendances/weekly-summary?schoolYear=...&weekNumber=...`
2. Có thể truyền thêm `gradeId` nếu muốn lọc theo khối
3. Hiển thị danh sách summary theo từng học sinh
4. Nếu chỉ muốn xem các học sinh thực sự có nghĩa vụ học trong tuần, lọc:
   - `totalRequiredLessonTypes > 0`

### 8.5 Export danh sách học sinh vắng trong tuần

1. Gọi `GET /api/management/v1/attendances/weekly-summary/absent?schoolYear=...&weekNumber=...`
2. Có thể truyền thêm `gradeId` nếu muốn export theo khối
3. Dùng trực tiếp kết quả để export vì endpoint này đã lọc sẵn chỉ còn học sinh vắng

### 8.6 Xem tổng quan lesson trong tuần

1. Gọi `GET /api/management/v1/attendances/weekly-lesson-summary?schoolYear=...&weekNumber=...`
2. Có thể truyền thêm `gradeId` nếu muốn lọc theo khối
3. Hiển thị theo nhóm `LessonType`
4. Trong mỗi nhóm, hiển thị:
   - ngày học
   - giờ bắt đầu
   - số học sinh đã tham gia

## 9. Danh sách endpoint tóm tắt

| Method | Path | Mục đích |
|------|------|------|
| GET | `/api/management/v1/attendances` | Lấy danh sách attendance |
| GET | `/api/management/v1/attendances/{id}` | Lấy chi tiết attendance |
| POST | `/api/management/v1/attendances` | Tạo attendance |
| PUT | `/api/management/v1/attendances/{id}` | Cập nhật attendance |
| DELETE | `/api/management/v1/attendances/{id}` | Xóa attendance |
| GET | `/api/management/v1/attendances/student/{userUuid}/weekly-summary` | Thống kê attendance theo tuần |
| GET | `/api/management/v1/attendances/weekly-summary/student` | Thống kê attendance theo tuần của 1 học sinh bằng request param |
| GET | `/api/management/v1/attendances/student/{userUuid}/weekly-summary/range` | Thống kê attendance theo khoảng tuần |
| GET | `/api/management/v1/attendances/weekly-summary/student/range` | Thống kê attendance theo khoảng tuần của 1 học sinh bằng request param |
| GET | `/api/management/v1/attendances/weekly-summary` | Thống kê attendance theo tuần của toàn bộ học sinh |
| GET | `/api/management/v1/attendances/weekly-summary/absent` | Chỉ lấy danh sách học sinh vắng trong tuần |
| GET | `/api/management/v1/attendances/weekly-lesson-summary` | Thống kê lesson trong tuần, nhóm theo lesson type |
