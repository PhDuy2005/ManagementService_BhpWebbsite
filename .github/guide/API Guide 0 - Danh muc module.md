# API Guide 0 - Danh mục module

## Mục đích

Tài liệu này là mục lục cho bộ frontend API guide trong thư mục `.github/guide`.

Nguyên tắc viết:
- Mỗi module có 1 file `.md` riêng
- Chỉ viết chi tiết module khi có yêu cầu tiếp theo
- Không gộp toàn bộ module vào cùng 1 file guide chi tiết

Mỗi file guide module sẽ có các phần sau:
- Danh sách API của module
- Đường dẫn API
- Input format
- Output format
- Các exception có thể trả về
- Mô tả luồng ngắn gọn của từng API
- Ghi chú ngắn về luồng liên quan sang module khác nếu có

## Danh sách module hiện có

### 1. Auth
- File: `API Guide 1 - Auth.md`
- Controller liên quan:
  - `AuthController`

### 2. User
- File: `API Guide 2 - User.md`
- Controller liên quan:
  - `UserController`

### 3. Student
- File: `API Guide 3 - Student.md`
- Controller liên quan:
  - `StudentController`

### 4. Grade
- File: `API Guide 4 - Grade.md`
- Controller liên quan:
  - `GradeController`

### 5. Lesson Type
- File: `API Guide 5 - Lesson Type.md`
- Controller liên quan:
  - `LessonTypeController`

### 6. Study Week
- File: `API Guide 6 - Study Week.md`
- Controller liên quan:
  - `StudyWeekController`

### 7. Timetable Template
- File: `API Guide 7 - Timetable Template.md`
- Controller liên quan:
  - `TimetableTemplateController`

### 8. Lesson
- File: `API Guide 8 - Lesson - Đa số hàm trong này chạy tự động.md`
- Controller liên quan:
  - `LessonController`

### 9. Period Setting
- File: `API Guide 9 - Period Setting.md`
- Controller liên quan:
  - `PeriodSettingController`

### 10. Period
- File: `API Guide 10 - Period.md`
- Controller liên quan:
  - `PeriodController`

### 11. Attendance
- File: `API Guide 11 - Attendance.md`
- Controller liên quan:
  - `AttendanceController`

### 12. Record Attendance
- File: `API Guide 12 - Record Attendance.md`
- Controller liên quan:
  - `RecordAttendanceController`

### 13. Penalty Tag
- File: `API Guide 13 - Penalty Tag.md`
- Controller liên quan:
  - `PenaltyTagController`

### 14. Penalty
- File: `API Guide 14 - Penalty.md`
- Controller liên quan:
  - `PenaltyController`

### 15. Cost Tag
- File: `API Guide 15 - Cost Tag.md`
- Controller liên quan:
  - `CostTagController`

### 16. Cost
- File: `API Guide 16 - Cost.md`
- Controller liên quan:
  - `CostController`

### 17. Online Lecture
- File: `API Guide 17 - Online Lecture.md`
- Controller liên quan:
  - `OnlineLectureController`

### 18. Learning File
- File: `API Guide 18 - Learning File.md`
- Controller liên quan:
  - `LearningFileController`

### 19. ThamSo
- File: `API Guide 19 - ThamSo.md`
- Controller liên quan:
  - `ThamSoController`

### 20. Employee RA Template
- File: `API Guide 20 - Employee RA Template.md`
- Controller liên quan:
  - `EmployeeRATemplateController`

### 21. gRPC Student Resolver
- File: `API Guide 21 - gRPC Student Resolver.md`
- gRPC controller liên quan:
  - `StudentResolverGrpcController`

## Ghi chú domain hiện có

- `Ghi chú domain - PeriodSetting-LessonType.md`
- `Ghi chú domain - EmployeeRATemplate-LessonEmployeeAssignment.md`

## Thứ tự nên viết guide chi tiết

Nếu viết theo luồng frontend, thứ tự hợp lý là:
1. Auth
2. Student
3. Grade
4. Lesson Type
5. Study Week
6. Timetable Template
7. Employee RA Template
8. Lesson
9. Period Setting
10. Period
11. Attendance
12. Record Attendance
13. Penalty Tag
14. Penalty
15. Cost Tag
16. Cost
17. Online Lecture
18. Learning File
19. ThamSo
20. User

## Ghi chú

- Một số API có phụ thuộc sang module khác. Trong guide chi tiết của từng module, phần mô tả luồng sẽ ghi ngắn gọn các bước gọi logic liên quan.
- Ví dụ:
  - `Study Week` có liên quan tới `Lesson` và `Employee RA Template`
  - `Employee RA Template` có liên quan tới `Timetable Template`, `Lesson`, `Record Attendance`
  - `Period` có liên quan tới `Student`, `Period Setting`, `Timetable Template`
  - `Attendance` có liên quan tới `Lesson`, `Student`, `Period`
  - `Online Lecture` và `Learning File` có liên quan tới `Student`, `Grade`, `Period`
