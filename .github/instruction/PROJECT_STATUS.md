# Project Status

Cap nhat tinh trang hien tai cua `ManagementService`.

## Done

### Student
- Da co `Student` entity, repository, service, controller
- Da co API public register:
  - `POST /api/management/v1/student/register`
- Da co API manager create/read/update:
  - `POST /api/management/v1/manager/student/register`
  - `GET /api/management/v1/manager/student/register?studentID=...&schoolYear=...`
  - `GET /api/management/v1/manager/student/register/{userUuid}`
  - `PUT /api/management/v1/manager/student/register?studentID=...&schoolYear=...`
  - `PUT /api/management/v1/manager/student/register/{userUuid}`
- Da co API fetch hoc sinh theo status:
  - `GET /api/management/v1/manager/students?studentStatus=...&schoolYear=...`
- Da ho tro pagination cho danh sach hoc sinh

### User for student
- Tu dong tao `User` khi hoc sinh dang ky
- Password mac dinh = so dien thoai hoc sinh

### Grade
- Da co `Grade` entity
- Da co CRUD API cho `Grade`
- Da co quan he n-n giua `Student` va `Grade`

### LessonType
- Da co `LessonType` entity
- Da co CRUD API cho `LessonType`
- Da seed du lieu mac dinh

### StudyWeek
- Da co `StudyWeek` entity
- Da co CRUD API cho `StudyWeek`
- Da co rule mac dinh tuan `CN -> T7`

### PeriodSetting
- Da co `PeriodSetting` entity
- Da co CRUD API cho `PeriodSetting`
- `PeriodSetting` dang dong vai tro template cho `Period`

### Period
- Da co `Period` entity
- Da co CRUD API cho `Period`
- Da lien ket voi `Student`
- Da lien ket voi `PeriodSetting`
- Da lien ket voi `TimetableTemplate`
- Da tinh `estimate_expire_date`
- Da cap nhat `Student.debt`
- Da set `student_first_enroll_date` dung 1 lan

### TimetableTemplate
- Da co `TimetableTemplate` entity
- Da co `TimetableTemplateItem`
- Da co CRUD API cho `TimetableTemplate`
- Da seed du lieu theo:
  - `K10`
  - `K11`
  - `K12`
  - `VDC`
  - `DGNL`

### Lesson
- Da co `Lesson` entity
- Da co CRUD API cho `Lesson`
- Da auto-generate `Lesson` khi tao `StudyWeek`
- `Lesson` la snapshot doc lap voi `TimetableTemplate`
- `real_lesson_length` cua lesson moi sinh mac dinh = `0`

### Attendance
- Da co `Attendance` entity
- Da co CRUD API cho `Attendance`
- Da validate hoc sinh chi duoc diem danh vao `Lesson` nam trong `Period` hop le
- Da tra ve thong tin attendance truoc do trong cung `{studyWeek, lessonType}` neu co
- Da co API thong ke di hoc/nghi hoc theo tung tuan cua hoc sinh
- Da co API thong ke theo `week range` cua hoc sinh

### Record Attendance
- Da co `RecordAttendance` entity
- Da co CRUD API cho `RecordAttendance`
- Chi ap dung cho `User` co role khac `STUDENT`
- Da unique theo cap `user + lesson`
- Da co thong ke theo tuan cho tung user, nhom theo `LessonType`
- Da co thong ke theo tuan cho toan bo non-student user
- `overtime` cho phep gia tri am

### Penalty va PenaltyTag
- Da co `PenaltyTag` entity va CRUD API
- Da co `Penalty` entity va CRUD API
- `Penalty` gan voi `lesson`, `user`, `content`
- `Penalty` ho tro many-to-many voi `PenaltyTag`

### Cost va CostTag
- Da co `CostTag` entity va CRUD API
- Da co `Cost` entity va CRUD API
- `Cost` tach rieng voi domain `Penalty`

### Materials
- Da co `OnlineLecture` entity va CRUD API
- Da co `LearningFile` entity va CRUD API
- Da co API student xem `OnlineLecture`
- Da co API student xem `LearningFile`
- Rule truy cap hoc lieu da dua tren:
  - `student_first_enroll_date`
  - `estimate_expire_date` muon nhat trong cac `PERIOD`
  - `GRADE` cua hoc sinh

### ThamSo
- Da co `ThamSo` entity
- Da co repository
- Dang luu counter SID theo key dang:
  - `K10-2026-SID`

### Auth foundation
- Da co `UserDetailsCustom`
- Login response da tra ve `roleName`
- Da co endpoint:
  - `POST /api/management/v1/auth/login`
  - `GET /api/management/v1/auth/account`
  - `GET /api/management/v1/auth/refresh`
  - `POST /api/management/v1/auth/logout`

### Technical fixes
- Da sua `equals/hashCode` de tranh `StackOverflowError`
- Da cap nhat `.gitignore`
- Da compile/build pass o cac lan kiem tra gan day

### Documentation
- Da co:
  - `Management Service (MS) - Business Summary.md`
  - `📘 Management Service Database Design (Final Version).md`
  - `FRONTEND_API_GUIDE.md`

## In Progress / Chua hoan chinh

### Security
- JWT claim va authority mapping chua chot hoan toan
- Authorization theo role chua enforce day du
- Nhieu API chua duoc khoa dung theo `MANAGER`, `STUDENT`, `TEACHER`, ...

### Git hygiene
- Repo tung co nhieu file cache/build bi stage
- `.gitignore` da bo sung, nhung index co the van can don sach them truoc khi commit

## Next

### Lesson API
- Them API fetch `Lesson`
- Loc theo `week`
- Loc theo `grade`
- Loc theo `student`

### Student timetable view
- Them API de hoc sinh xem lich hoc thuc te theo `Student` hoac `Period`

### Security completion
- Map role tu JWT thanh authority
- Chan `/manager/**` theo role
- Chan cac API noi bo khac theo dung role

### Attendance
- Hoan thien them filter attendance theo `lesson`, `week`, `student`
- Neu can, tach them dashboard summary cho manager

### Timesheet
- Tao entity `Timesheet`
- Them API cho giao vien / tro giang

### FE support APIs
- Filter `TimetableTemplate` theo `grade + schoolYear`
- Filter `Period` theo `student`
- Them endpoint option/dropdown tong hop neu can

## Blocked / Can quyet dinh

### Security model
- Chi dung `role-based`
- Hoac dung `role + permission`

### Lesson API scope
- Chi fetch/read truoc
- Hoac full CRUD ngay tu dau

### Attendance model
- Gan theo tung `Lesson`
- Hoac them mot tang nghiep vu khac cho buoi hoc nhom
