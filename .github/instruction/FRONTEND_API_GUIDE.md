# Frontend API Guide

Tai lieu nay dung de frontend nam nhanh cac API chinh dang co trong `ManagementService`.

Luu y:
- Swagger da co san va la nguon truth chi tiet nhat cho schema runtime.
- Tai lieu nay uu tien goc nhin frontend: man hinh nao goi API nao, field nao can gui, field nao backend tu sinh.
- Base path hien tai: `/api/management/v1`

## 1. Quy uoc chung

### 1.1 Dinh danh
- `UUID`: dung cho cac object nhu `user`, `period`, `period_setting`, `lesson_type`, `study_week`, `timetable_template`
- `gradeId`: kieu `Long`
- `studentID` hay `SID`: chuoi do manager nhap/quan ly

### 1.2 Dinh dang thoi gian
- `LocalDate`: `YYYY-MM-DD`
- `LocalTime`: `HH:mm:ss`
- `DayOfWeek`: dung enum Java mac dinh
  - `SUNDAY`, `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`

### 1.3 Dang response
- Da so API tra JSON object hoac JSON array truc tiep
- API danh sach hoc sinh theo status tra:
  - `meta`
  - `result`

## 2. Auth

### 2.1 Dang nhap
`POST /auth/login`

Request:
```json
{
  "email": "manager@example.com",
  "password": "123456"
}
```

Response chinh:
```json
{
  "access_token": "...",
  "user": {
    "id": "uuid",
    "email": "manager@example.com",
    "fullName": "Manager"
  },
  "role": {
    "roleId": 3,
    "roleName": "MANAGER"
  }
}
```

Luu y frontend:
- Refresh token dang duoc tra qua cookie `refresh_token`
- FE can giu cookie khi goi `/auth/refresh`

### 2.2 Lay thong tin tai khoan hien tai
`GET /auth/account`

Response:
- `user`
- `role`

### 2.3 Refresh token
`GET /auth/refresh`

Yeu cau:
- request phai gui kem cookie `refresh_token`

### 2.4 Dang xuat
`POST /auth/logout`

Tac dung:
- backend xoa refresh token va expire cookie

## 3. Du lieu danh muc

### 3.1 Grade
- `GET /grades`
- `GET /grades/{id}`
- `POST /grades`
- `PUT /grades/{id}`
- `DELETE /grades/{id}`

Request create/update:
```json
{
  "name": "K10"
}
```

Dung cho:
- dropdown khoi
- mapping khoi cho student, period setting, timetable template

### 3.2 Lesson Type
- `GET /lesson-types`
- `GET /lesson-types/{id}`
- `POST /lesson-types`
- `PUT /lesson-types/{id}`
- `DELETE /lesson-types/{id}`

Request create/update:
```json
{
  "name": "Đại số",
  "lessonTime": 120
}
```

Dung cho:
- cau hinh loai buoi hoc
- cau hinh period setting
- cau hinh timetable template

## 4. Student

### 4.1 Hoc sinh tu dang ky nhan tu van
`POST /student/register`

Request:
```json
{
  "fullName": "Nguyen Van A",
  "phoneNumber": "0900000001",
  "parentName": "Nguyen Van B",
  "parentNumber": "0900000002",
  "fbLink": "https://facebook.com/example",
  "email": "student@example.com",
  "school": "THPT ABC",
  "className": "10A1",
  "schoolYear": 2026,
  "gradeIds": [1]
}
```

Backend tu xu ly:
- tao `User`
- tao `Student`
- password mac dinh = `phoneNumber`
- de trong cac gia tri van hanh nhu `student_first_enroll_date`

### 4.2 Manager tao hoc sinh
`POST /manager/student/register`

Request:
```json
{
  "studentId": "K10-10013",
  "fullName": "Nguyen Van A",
  "phoneNumber": "0900000001",
  "parentName": "Nguyen Van B",
  "parentNumber": "0900000002",
  "fbLink": "https://facebook.com/example",
  "email": "student@example.com",
  "school": "THPT ABC",
  "className": "10A1",
  "studentStatus": "WAITING",
  "schoolYear": 2026,
  "gradeIds": [1]
}
```

`studentStatus` hien co:
- `WAITING`
- `ACTIVE`
- `INACTIVE`

### 4.3 Lay danh sach hoc sinh theo status
`GET /manager/students?studentStatus=WAITING`

Co the them:
- `schoolYear`
- `page`
- `size`
- `sort`

Vi du:
`GET /manager/students?studentStatus=ACTIVE&schoolYear=2026&page=0&size=20`

Response:
```json
{
  "meta": {
    "page": 1,
    "pageSize": 20,
    "totalPages": 3,
    "totalItems": 55
  },
  "result": [
    {
      "user_uuid": "uuid",
      "student_id": "K10-10013",
      "user_fullname": "Nguyen Van A"
    }
  ]
}
```

### 4.4 Lay chi tiet hoc sinh
Co 2 cach:

Theo SID + nam hoc:
`GET /manager/student/register?studentID=K10-10013&schoolYear=2026`

Theo `user_uuid`:
`GET /manager/student/register/{userUuid}`

### 4.5 Cap nhat hoc sinh
Co 2 cach:

Theo SID + nam hoc:
`PUT /manager/student/register?studentID=K10-10013&schoolYear=2026`

Theo `user_uuid`:
`PUT /manager/student/register/{userUuid}`

Request update la partial update, vi du:
```json
{
  "fullName": "Nguyen Van A Updated",
  "studentStatus": "ACTIVE",
  "gradeIds": [1, 2]
}
```

### 4.6 Response student
Field FE hay dung:
- `user_uuid`
- `student_id`
- `user_fullname`
- `user_phone_number`
- `parent_name`
- `parent_number`
- `fb_link`
- `user_email`
- `school`
- `student_class`
- `student_status`
- `student_first_enroll_date`
- `school_year`
- `debt`
- `grades`

Luu y:
- `debt` = tong debt cua tat ca `PERIOD`
- `student_first_enroll_date` duoc set 1 lan khi hoc sinh co `PERIOD` dau tien

## 5. Period Setting

Day la template khoa hoc.

### 5.1 CRUD
- `GET /period-settings`
- `GET /period-settings/{id}`
- `POST /period-settings`
- `PUT /period-settings/{id}`
- `DELETE /period-settings/{id}`

### 5.2 Request create
```json
{
  "name": "K10-2026-12W",
  "numberOfWeek": 12,
  "gradeId": 1,
  "applyFrom": "2026-01-01",
  "schoolYear": 2026,
  "tuition": 3500000,
  "lessonTypeConfigs": [
    {
      "lessonTypeId": "uuid-lesson-type",
      "lessonsPerWeek": 2,
      "sortOrder": 1
    }
  ]
}
```

Dung cho:
- manager cau hinh goi hoc mac dinh
- frontend form tao template khoa hoc

## 6. Timetable Template

Day la template lich hoc tuan, doc lap voi `LESSON`.

### 6.1 CRUD
- `GET /timetable-templates`
- `GET /timetable-templates/{id}`
- `POST /timetable-templates`
- `PUT /timetable-templates/{id}`
- `DELETE /timetable-templates/{id}`

### 6.2 Request create
```json
{
  "name": "K12-2026-DEFAULT",
  "gradeId": 3,
  "schoolYear": 2026,
  "applyFrom": "2026-01-01",
  "active": true,
  "items": [
    {
      "lessonTypeId": "uuid-dai-so-12",
      "dayOfWeek": "SUNDAY",
      "startTime": "07:15:00",
      "sortOrder": 1
    },
    {
      "lessonTypeId": "uuid-hinh-hoc",
      "dayOfWeek": "THURSDAY",
      "startTime": "15:00:00",
      "sortOrder": 2
    }
  ]
}
```

Dung cho:
- man hinh cau hinh lich hoc mau theo khoi
- man hinh cho hoc sinh xem cac buoi co the hoc trong tuan sau khi dang ky period

Luu y:
- sua `TIMETABLE_TEMPLATE` khong lam thay doi `LESSON` da duoc tao truoc do

## 7. Period

Day la instance hoc thuc te cua hoc sinh.

### 7.1 CRUD
- `GET /periods`
- `GET /periods/{id}`
- `POST /periods`
- `PUT /periods/{id}`
- `DELETE /periods/{id}`

### 7.2 Request create
```json
{
  "userUuid": "student-user-uuid",
  "periodSettingId": "period-setting-uuid",
  "timetableTemplateId": "timetable-template-uuid",
  "tuitionStatus": "UNPAID",
  "enrollDate": "2026-04-25",
  "debt": 3500000,
  "periodStartWeek": 10,
  "useStudyWeekStartDate": true
}
```

Co the gui them cac field override:
- `gradeId`
- `weekLeft`
- `numberOfWeek`
- `schoolYear`
- `tuition`
- `note`

### 7.3 Y nghia nghiep vu
- `PERIOD_SETTING` = template khoa hoc
- `TIMETABLE_TEMPLATE` = template lich hoc tuan
- `PERIOD` gan hoc sinh vao mot goi hoc cu the

### 7.4 Field frontend can luu y
- `estimate_expire_date` duoc backend tu tinh
- `is_editted_from_setting = true` khi period khac template o cac field cau hinh chinh
- `timetable_template` duoc tra ve de FE hien lich hoc mau cho hoc sinh

## 8. Study Week

### 8.1 CRUD
- `GET /study-weeks`
- `GET /study-weeks/{id}`
- `POST /study-weeks`
- `PUT /study-weeks/{id}`
- `DELETE /study-weeks/{id}`

### 8.2 Request create
```json
{
  "weekNumber": 1,
  "schoolYear": 2026
}
```

Hoac chi ro ngay:
```json
{
  "weekNumber": 1,
  "schoolYear": 2026,
  "startDate": "2026-01-04",
  "endDate": "2026-01-10"
}
```

Rule backend:
- neu khong gui `startDate` va `endDate`, backend tu tinh mac dinh CN -> T7
- moi khi tao `STUDY_WEEK`, backend tu dong sinh `LESSON` tu `TIMETABLE_TEMPLATE` dang active va hop le

## 9. Lesson

Hien tai da co entity `LESSON` va logic auto-generate khi tao `STUDY_WEEK`.

Trang thai hien tai:
- chua co API CRUD/fetch rieng cho `LESSON`
- frontend chua the goi endpoint lesson truc tiep

Neu frontend can:
- lich hoc theo tuan
- lich hoc theo hoc sinh
- lich hoc theo khoi

thi backend can bo sung API `LESSON` o buoc tiep theo.

Luu y:
- `real_lesson_length` cua lesson moi sinh tu `STUDY_WEEK` mac dinh = `0`
- Sau khi buoi hoc dien ra, backend co the cap nhat `real_lesson_length` bang thoi gian thuc te

## 10. Attendance

### 10.1 CRUD
- `GET /attendances`
- `GET /attendances/{id}`
- `POST /attendances`
- `PUT /attendances/{id}`
- `DELETE /attendances/{id}`

### 10.2 Request create
```json
{
  "userUuid": "student-user-uuid",
  "lessonUuid": "lesson-uuid",
  "attendanceTime": "2026-04-27T17:45:00"
}
```

Neu khong gui `attendanceTime`, backend tu lay thoi diem hien tai.

### 10.3 Rule nghiep vu
- Diem danh theo cap `Student + Lesson`
- Mot hoc sinh khong duoc diem danh 2 lan cho cung 1 `Lesson`
- Hoc sinh phai co `Period` hop le voi `Lesson` do trong tuan tuong ung
- Moi tuan, hoc sinh phai di it nhat 1 `Lesson` cho moi `LessonType` bat buoc
- He thong khong cam hoc sinh di nhieu `Lesson` cung `LessonType` trong cung 1 tuan

### 10.4 Response attendance
Response co them field:
- `previous_same_week_lesson_type_attendance`

Field nay tra ve lan attendance truoc do cua cung:
- `student`
- `studyWeek`
- `lessonType`

Neu chua co lan nao truoc do thi field nay = `null`.

### 10.5 Thong ke tuan
`GET /attendances/student/{userUuid}/weekly-summary?schoolYear=2026`

Co the them:
- `weekNumber`

Thong ke theo week range:
`GET /attendances/student/{userUuid}/weekly-summary/range?schoolYear=2026&fromWeekNumber=1&toWeekNumber=4`

Response thong ke:
- tong so `LessonType` bat buoc trong tuan
- so `LessonType` da diem danh
- so `LessonType` con thieu
- danh sach record diem danh theo tung `LessonType`

## 11. Record Attendance

Dung cho doi tuong khong phai student, nhu TA / giao vien / cong tac vien.

### 11.1 CRUD
- `GET /record-attendances`
- `GET /record-attendances/{id}`
- `POST /record-attendances`
- `PUT /record-attendances/{id}`
- `DELETE /record-attendances/{id}`

### 11.2 Request create
```json
{
  "userUuid": "staff-user-uuid",
  "lessonUuid": "lesson-uuid",
  "recordAttendanceTime": "2026-04-27T17:45:00",
  "lessonTime": 90,
  "overtime": 15
}
```

Rule:
- `userUuid` phai la user co role khac `STUDENT`
- moi `user + lesson` chi co toi da 1 `record attendance`
- `overtime` co the am de the hien di tre / ve som

### 11.3 Thong ke tuan cho tung user
`GET /record-attendances/user/{userUuid}/weekly-summary?schoolYear=2026&weekNumber=10`

Tra ve:
- thong tin user
- thong tin tuan
- danh sach summary theo `lessonType`
- tong so record
- tong `lessonTime`
- tong `overtime`

### 11.4 Thong ke tuan cho toan bo non-student user
`GET /record-attendances/weekly-summary?schoolYear=2026&weekNumber=10`

Tra ve:
- danh sach summary theo tung user khong phai student

## 12. Penalty va PenaltyTag

### 12.1 PenaltyTag CRUD
- `GET /penalty-tags`
- `GET /penalty-tags/{id}`
- `POST /penalty-tags`
- `PUT /penalty-tags/{id}`
- `DELETE /penalty-tags/{id}`

### 12.2 Penalty CRUD
- `GET /penalties`
- `GET /penalties/{id}`
- `POST /penalties`
- `PUT /penalties/{id}`
- `DELETE /penalties/{id}`

Request create penalty:
```json
{
  "lessonUuid": "lesson-uuid",
  "userUuid": "staff-user-uuid",
  "content": "Di tre 20 phut",
  "tagIds": [1, 2]
}
```

Rule:
- penalty hien tai ap dung cho user khong phai `STUDENT`
- mot penalty co the gan nhieu `PenaltyTag`

## 13. Cost va CostTag

### 13.1 CostTag CRUD
- `GET /cost-tags`
- `GET /cost-tags/{id}`
- `POST /cost-tags`
- `PUT /cost-tags/{id}`
- `DELETE /cost-tags/{id}`

### 13.2 Cost CRUD
- `GET /costs`
- `GET /costs/{id}`
- `POST /costs`
- `PUT /costs/{id}`
- `DELETE /costs/{id}`

Request create cost:
```json
{
  "name": "Tien dien thang 4",
  "paidByUserUuid": "user-uuid",
  "amount": 1500000,
  "paidStatus": "SAVED",
  "debt": 0,
  "confirmedByUserUuid": "manager-uuid",
  "costTagId": 1
}
```

## 14. Luong frontend de nghi

### 10.1 Luong manager tao cau hinh hoc
1. Goi `GET /grades`
2. Goi `GET /lesson-types`
3. Tao `period-setting`
4. Tao `timetable-template`
5. Tao `study-week`

### 10.2 Luong manager tao hoc sinh va dang ky hoc
1. Tao hoc sinh bang `POST /manager/student/register`
2. Lay danh sach `period-settings`
3. Lay danh sach `timetable-templates`
4. Tao `period` cho hoc sinh

### 10.3 Luong hoc sinh tu dang ky nhan tu van
1. Goi `POST /student/register`
2. Manager xem danh sach hoc sinh `WAITING`
3. Manager tao `PERIOD` khi chot tu van

## 15. Cac diem frontend can tranh

- Khong tu tinh `estimate_expire_date` o frontend
- Khong tu sua `debt` cua student
- Khong coi `TIMETABLE_TEMPLATE` la lich hoc thuc te da dien ra
- Khi tao `PERIOD`, neu da co `periodSettingId` va `timetableTemplateId` thi frontend nen uu tien gui 2 field nay
- Khi can tra cuu hoc sinh, uu tien dung `user_uuid`; `studentID + schoolYear` hop cho man hinh van hanh

## 16. Goi y bo sung tiep theo

Neu can ho tro frontend tot hon nua, nen bo sung:
- API filter `PERIOD` theo student
- API filter `TIMETABLE_TEMPLATE` theo `grade + schoolYear`
- API option/dropdown tong hop cho dashboard manager

## 17. Materials

### 17.1 Online Lecture CRUD
- `GET /online-lectures`
- `GET /online-lectures/{id}`
- `POST /online-lectures`
- `PUT /online-lectures/{id}`
- `DELETE /online-lectures/{id}`

Request create:
```json
{
  "studyWeekId": "week-uuid",
  "gradeId": 1,
  "name": "Ham so bac hai",
  "overview": "Tong hop cong thuc",
  "link": "https://example.com/lecture",
  "validFrom": "2026-04-01",
  "validTo": "2026-05-15"
}
```

### 17.2 Learning File CRUD
- `GET /learning-files`
- `GET /learning-files/{id}`
- `POST /learning-files`
- `PUT /learning-files/{id}`
- `DELETE /learning-files/{id}`

Request create:
```json
{
  "name": "Tai lieu chuong 1",
  "gradeId": 1,
  "overview": "Bai tap co ban",
  "chapter": "Chuong 1",
  "link": "https://example.com/file",
  "validFrom": "2026-04-01",
  "validTo": "2026-05-15"
}
```

### 17.3 Student xem hoc lieu
- `GET /online-lectures/student/{userUuid}`
- `GET /learning-files/student/{userUuid}`

Rule truy cap:
- hoc sinh phai co `student_first_enroll_date`
- hoc sinh phai co it nhat 1 `PERIOD`
- chi xem duoc hoc lieu thuoc `GRADE` cua minh
- cua so truy cap = tu `student_first_enroll_date` den `estimate_expire_date` muon nhat trong cac `PERIOD`
- hoc lieu duoc tra ve neu khoang `validFrom -> validTo` overlap voi cua so truy cap nay
