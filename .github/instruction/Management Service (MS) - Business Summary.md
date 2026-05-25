---
title: Management Service (MS) - Business Summary
---

# Management Service (MS) - Business Summary

## 1. Muc tieu nghiep vu

Management Service la service chiu trach nhiem quan ly van hanh chinh cua he thong day them, bao gom:

- Quan ly hoc sinh, khoa hoc, lich hoc
- Quan ly attendance va timesheet
- Quan ly tai lieu, bai giang
- Quan ly van hanh noi bo co ban

MS la core business service, cung cap du lieu nen cho cac service khac.

## 2. Actors

He thong gom cac vai tro chinh:

| Role | Mo ta |
|------|------|
| Teacher | Chu he thong, toan quyen |
| Manager | Quan ly van hanh |
| TA | Tro giang |
| Colab Teacher | Giao vien hop tac |
| Student | Hoc sinh |

## 3. Cac domain chinh

### 3.1 Student Management

Chuc nang:
- Tao / cap nhat / quan ly ho so hoc sinh
- Theo doi trang thai hoc tap
- Quan ly thong tin lien he va phan loai khoi hoc

Thong tin chinh:
- Thong tin ca nhan: ten, SDT, phu huynh, truong, lop
- Trang thai: `WAITING | ACTIVE | INACTIVE`
- `student_first_enroll_date`: ngay dang ky period dau tien
- `debt`: tong no hoc phi tu tat ca period

Rule:
- `(student_id, school_year)` la unique

### 3.2 Course / Period

Dinh nghia:
- "Khoa hoc" = 1 chu ky hoc, thuong khoang 12 tuan

Chuc nang:
- Cau hinh khoa hoc bang `PERIOD_SETTING`
- Gan `PERIOD` cho hoc sinh
- Theo doi hoc phi, so tuan, ngay bat dau / ket thuc du kien

### 3.3 Grade va Lesson Type

Grade:
- K10
- K11
- K12
- DGNL
- VDC

Lesson Type:
- Dai so
- Hinh hoc
- DGNL
- VDC

Muc dich:
- Phan loai noi dung hoc
- Lam nen cho template lich hoc va lesson thuc te

### 3.4 Weekly Timetable Template

Chuc nang:
- Luu cac khung gio hoc co the chon trong tuan
- Gan theo grade, schoolYear va applyFrom
- PERIOD tham chieu den template nay de hoc sinh xem cac option lich hoc
- Co the gan kem template phan cong nhan su cho tung khung gio

Rule nghiep vu:
- Template lich tuan doc lap voi LESSON
- Neu sua template, cac lesson da dien ra khong duoc bi thay doi nguoc
- Trong moi lesson type, hoc sinh co the chon 1 buoi bat ky de di hoc trong tuan

### 3.4.1 Employee RA Template

Chuc nang:
- Gan lien voi `TimetableTemplate`
- Dinh nghia nhan su nao du kien phu trach tung slot hoc trong tuan
- Moi item mo ta:
  - `lessonType`
  - `dayOfWeek`
  - `startTime`
  - `user` khong phai `STUDENT`

Rule nghiep vu:
- `Employee RA Template` la template phan cong, khong phai `RecordAttendance`
- Khi tao `StudyWeek`, he thong sinh `Lesson` nhu cu va dong thoi sinh phan cong nhan su cho `Lesson`
- Phan cong nhan su thuc te cua lesson duoc luu thanh `LessonEmployeeAssignment`

### 3.5 Study Week va Lesson

Study Week:
- Xac dinh cac tuan hoc cua nam hoc
- Mac dinh start date la Chu Nhat, end date la Thu Bay

Lesson:
- Thuoc 1 study week
- Thuoc 1 lesson type
- Co ngay hoc va gio hoc cu the
- La du lieu thuc te / snapshot
- Co the co danh sach nhan su duoc phan cong truoc cho buoi hoc

### 3.6 Attendance

Chuc nang:
- Ghi nhan hoc sinh co mat theo tung lesson
- Diem danh theo cap `Student + Lesson`
- Moi hoc sinh trong moi tuan phai co it nhat 1 attendance cho moi `LessonType` bat buoc
- He thong khong cam hoc sinh di nhieu hon 1 lesson cung `LessonType` trong cung 1 tuan
- Khi diem danh, can tra ve thong tin attendance truoc do trong cung `{studyWeek, lessonType}` neu co

### 3.7 Timesheet

Chuc nang:
- Ghi nhan gio lam cua TA
- `RECORD_ATTENDANCE` phuc vu diem danh / cham cong doi tuong khong phai student
- Doi tuong ap dung hien tai: user co role khac `STUDENT`
- Co thong ke theo tuan cho tung user va toan bo non-student user, nhom theo `LessonType`
- `overtime` co the am de the hien di tre / ve som
- `RECORD_ATTENDANCE` doc lap voi du lieu phan cong nhan su cua lesson

### 3.8 Penalty

Chuc nang:
- Ghi nhan phat cho doi tuong khong phai student theo tung lesson
- Ho tro gan `PenaltyTag` cho penalty

### 3.9 Cost System

Chuc nang:
- Quan ly chi phi van hanh
- `CostTag` la nhan rieng cua domain cost
- Khong dung chung voi `PenaltyTag`

### 3.10 Materials

Chuc nang:
- Luu file va bai giang online theo grade / week
- Hoc sinh chi duoc xem hoc lieu thuoc `GRADE` cua minh
- Hoc sinh duoc xem hoc lieu trong cua so tu `student_first_enroll_date` den `estimate_expire_date` muon nhat trong cac `PERIOD`

### 3.9 Finance

Chuc nang:
- Theo doi hoc phi hoc sinh
- Theo doi cong no
- Ghi nhan chi phi van hanh co ban

## 4. Nguyen tac du lieu quan trong

- `PERIOD_SETTING` la template cua `PERIOD`
- `TIMETABLE_TEMPLATE` la template lich hoc tuan
- `EMPLOYEE_RA_TEMPLATE` la template phan cong nhan su di kem `TIMETABLE_TEMPLATE`
- `LESSON` la lich hoc thuc te, doc lap voi template
- `LESSON_EMPLOYEE_ASSIGNMENT` la danh sach nhan su duoc gan truoc cho lesson
- Khi tao `STUDY_WEEK`, he thong tu dong sinh `LESSON` tu `TIMETABLE_TEMPLATE` dang co hieu luc
- Khi tao `STUDY_WEEK`, he thong tu dong sinh `LESSON_EMPLOYEE_ASSIGNMENT` dua tren `EMPLOYEE_RA_TEMPLATE` neu co
- `STUDENT.debt = sum(PERIOD.debt)`
- `student_first_enroll_date` chi duoc set 1 lan

## 5. Tom tat

MS quan ly cac domain chinh:
- Student
- Period / Period Setting
- Timetable Template
- Study Week / Lesson
- Attendance / Timesheet
- Materials
- Finance co ban

Day la nen tang du lieu loi cho he thong microservice.
