---
title: "Management Service Database Design (Final Version)"
---

# Management Service - Database Design

## 1. User & Role

### 1.1 USER

| Field | Type | Description |
|------|------|------------|
| user_uuid | UUID (PK) | Dinh danh nguoi dung |
| user_fullname | string | Ho ten |
| user_phone_number | string | SDT |
| fb_link | string | Link Facebook |
| user_email | string | Email |
| password | string | Mat khau da ma hoa |
| role_id | FK | Lien ket ROLE |

### 1.2 ROLE

| Field | Type | Description |
|------|------|------------|
| role_id | PK | ID vai tro |
| role_name | string | Ten vai tro |

Enum `role_name`:
- TEACHER
- MANAGER
- TA
- COLAB_TEACHER
- STUDENT

## 2. Student & Grade

### 2.1 STUDENT

| Field | Type | Description |
|------|------|------------|
| user_uuid | PK, FK | Lien ket USER |
| student_id | string | Ma hoc sinh nghiep vu |
| parent_name | string | Ten phu huynh |
| parent_number | string | SDT phu huynh |
| school | string | Truong |
| student_class | string | Lop |
| student_status | enum | Trang thai hoc |
| student_first_enroll_date | date | Ngay dang ky PERIOD dau tien |
| school_year | int | Nam hoc |
| debt | number | Tong cong no tu tat ca PERIOD |

Enum `student_status`:
- WAITING
- ACTIVE
- INACTIVE

Constraints:
- UNIQUE(student_id, school_year)

Notes:
- `student_first_enroll_date` chi duoc set 1 lan khi hoc sinh dang ky PERIOD dau tien
- `debt` = tong `debt` cua tat ca PERIOD cua hoc sinh

### 2.2 GRADE

| Field | Type | Description |
|------|------|------------|
| grade_id | PK | ID khoi |
| grade_name | string | Ten khoi |

Suggested values:
- K10
- K11
- K12
- VDC
- DGNL

### 2.3 THAMSO

| Field | Type | Description |
|------|------|------------|
| config_key | PK | Key dang key-value |
| config_value | string | Value |

Notes:
- Dung de luu bo dem SID theo key format `[TenKhoi]-[NamHoc]-SID`
- Vi du: `K10-2026-SID -> 10013`

## 3. Period

### 3.1 PERIOD_SETTING

| Field | Type | Description |
|------|------|------------|
| uuid_period_setting | PK | ID setting |
| period_setting_name | string | Ten setting |
| number_of_week | int | So tuan |
| grade_id | FK | Khoi |
| apply_from | date | Ap dung tu |
| school_year | int | Nam hoc |
| tuition | number | Hoc phi |

Notes:
- `PERIOD_SETTING` la template cua `PERIOD`

### 3.2 PERIOD_SETTING_LESSON_TYPE

| Field | Type | Description |
|------|------|------------|
| pslt_uuid | PK | ID |
| uuid_period_setting | FK | Setting |
| lesson_type_uuid | FK | Loai buoi hoc |
| lessons_per_week | int | So buoi / tuan |
| sort_order | int | Thu tu |

### 3.3 PERIOD

| Field | Type | Description |
|------|------|------------|
| period_uuid | PK | ID khoa hoc |
| user_uuid | FK | Hoc sinh |
| week_left | int | So tuan con lai |
| number_of_week | int | Tong so tuan |
| grade_id | FK | Khoi |
| school_year | int | Nam hoc |
| tuition | number | Hoc phi |
| tuition_status | enum | Trang thai hoc phi |
| enroll_date | date | Ngay dang ky |
| estimate_expire_date | date | Ngay het han du kien |
| debt | number | Cong no rieng cua period |
| note | string | Ghi chu |
| period_start_week | int | Tuan bat dau |
| uuid_period_setting | FK | Setting nguon |
| timetable_template_uuid | FK | Template thoi khoa bieu tuan |
| is_editted_from_setting | boolean | Co sua khac setting hay khong |
| use_study_week_start_date | boolean | Co anchor vao Chu Nhat cua study week hay khong |

Enum `tuition_status`:
- PAID
- UNPAID
- PARTIAL

Notes:
- `PERIOD` la instance cua `PERIOD_SETTING`
- `debt` cua STUDENT = tong `debt` cua cac PERIOD
- `estimate_expire_date` duoc tinh tu `enroll_date` va `number_of_week`
- `timetable_template_uuid` cho phep hoc sinh xem cac khung gio hoc co the chon trong tuan

## 4. Timetable Template

### 4.1 TIMETABLE_TEMPLATE

| Field | Type | Description |
|------|------|------------|
| timetable_template_uuid | PK | ID template |
| timetable_template_name | string | Ten template |
| grade_id | FK | Khoi |
| school_year | int | Nam hoc |
| apply_from | date | Ap dung tu |
| active | boolean | Con hieu luc hay khong |

Notes:
- Day la template lich hoc tuan, doc lap voi LESSON
- Sua template khong duoc tac dong nguoc den LESSON da dien ra

### 4.2 TIMETABLE_TEMPLATE_ITEM

| Field | Type | Description |
|------|------|------------|
| timetable_template_item_uuid | PK | ID item |
| timetable_template_uuid | FK | Template cha |
| lesson_type_uuid | FK | Loai buoi hoc |
| day_of_week | enum | Thu trong tuan |
| start_time | time | Gio bat dau |
| sort_order | int | Thu tu hien thi |

Notes:
- Moi item la 1 khung gio hoc trong tuan
- Hoc sinh dang ky PERIOD co template nay se duoc chon 1 buoi bat ky cho moi lesson type trong tuan

### 4.3 EMPLOYEE_RA_TEMPLATE

| Field | Type | Description |
|------|------|------------|
| employee_ra_template_uuid | PK | ID template |
| employee_ra_template_name | string | Ten template |
| timetable_template_uuid | FK, unique | Timetable template duoc gan |

Notes:
- Moi `TIMETABLE_TEMPLATE` co toi da 1 `EMPLOYEE_RA_TEMPLATE`
- Day la template phan cong nhan su, khong phai du lieu `RECORD_ATTENDANCE`

### 4.4 EMPLOYEE_RA_TEMPLATE_ITEM

| Field | Type | Description |
|------|------|------------|
| employee_ra_template_item_uuid | PK | ID item |
| employee_ra_template_uuid | FK | Template cha |
| lesson_type_uuid | FK | Loai buoi hoc |
| user_uuid | FK | Nhan su du kien duoc phan cong |
| day_of_week | enum | Thu trong tuan |
| start_time | time | Gio bat dau |
| sort_order | int | Thu tu hien thi |

Notes:
- Moi item phai khop voi mot slot da ton tai trong `TIMETABLE_TEMPLATE`
- `user_uuid` phai la user khong phai `STUDENT`

## 5. Lesson System

### 5.1 LESSON_TYPE

| Field | Type | Description |
|------|------|------------|
| lesson_type_uuid | PK | ID loai buoi hoc |
| lesson_type_name | string | Ten |
| lesson_time | int | Thoi luong (phut) |

### 5.2 STUDY_WEEK

| Field | Type | Description |
|------|------|------------|
| week_uuid | PK | ID tuan |
| week_number | int | So thu tu tuan |
| school_year | int | Nam hoc |
| week_start_date | date | Ngay bat dau |
| week_end_date | date | Ngay ket thuc |

### 5.3 LESSON

| Field | Type | Description |
|------|------|------------|
| lesson_uuid | PK | ID buoi hoc |
| week_uuid | FK | Tuan |
| lesson_type_uuid | FK | Loai |
| lesson_date | date | Ngay hoc |
| lesson_start_time | time | Gio bat dau |
| real_lesson_length | int | Thoi gian thuc te |
| grade_id | FK | Khoi |

Notes:
- `LESSON` la snapshot lich hoc thuc te
- `LESSON` khong duoc bind cung de tu dong thay doi theo `TIMETABLE_TEMPLATE`
- Khi tao `STUDY_WEEK`, he thong se sinh `LESSON` tu `TIMETABLE_TEMPLATE` dang active va co `apply_from <= week_start_date`
- Neu cung mot `grade + school_year` co nhieu template hop le, he thong lay template moi nhat theo `apply_from`

### 5.4 LESSON_EMPLOYEE_ASSIGNMENT

| Field | Type | Description |
|------|------|------------|
| lesson_employee_assignment_uuid | PK | ID |
| lesson_uuid | FK | Lesson |
| user_uuid | FK | Nhan su duoc phan cong |

Notes:
- Unique theo cap `(lesson_uuid, user_uuid)`
- Duoc sinh tu dong khi tao `LESSON` neu `TIMETABLE_TEMPLATE` co `EMPLOYEE_RA_TEMPLATE`
- Day la du lieu phan cong nhan su, khong phai `RECORD_ATTENDANCE`

## 6. Attendance

### 6.1 ATTENDANCE

| Field | Type | Description |
|------|------|------------|
| attendance_uuid | PK | ID |
| attd_time | datetime | Thoi gian diem danh |
| user_uuid | FK | Hoc sinh |
| lesson_uuid | FK | Buoi hoc |

Notes:
- `ATTENDANCE` phuc vu diem danh hoc sinh
- Unique theo cap `(user_uuid, lesson_uuid)`
- Trong mot `study_week`, hoc sinh phai co it nhat 1 `ATTENDANCE` cho moi `lesson_type` bat buoc
- He thong van cho phep hoc sinh co nhieu `ATTENDANCE` cho nhieu `LESSON` cung `lesson_type` trong cung tuan
- Khi tra chi tiet attendance, can co thong tin attendance truoc do trong cung `{study_week, lesson_type}` neu co

### 6.2 RECORD_ATTENDANCE

| Field | Type | Description |
|------|------|------------|
| ra_attd_uuid | PK | ID |
| user_uuid | FK | Nhan su |
| ra_attd_time | datetime | Thoi gian |
| lesson_uuid | FK | Buoi hoc |
| ra_lesson_time | int | Thoi gian tinh |
| ra_overtime | int | Tang ca |

Notes:
- `RECORD_ATTENDANCE` phuc vu doi tuong khong phai student
- He thong hien tai chi chap nhan `User` co role khac `STUDENT`
- Unique theo cap `(user_uuid, lesson_uuid)`
- Co thong ke theo tuan, nhom theo `lesson_type`
- `ra_overtime` co the am de the hien di tre / ve som

### 6.3 PENALTY

| Field | Type | Description |
|------|------|------------|
| penalty_uuid | PK | ID |
| lesson_uuid | FK | Buoi hoc |
| user_uuid | FK | Nhan su |
| penalty_content | text | Noi dung phat |

### 6.4 PENALTY_TAG

| Field | Type | Description |
|------|------|------------|
| penalty_tag_id | PK | ID |
| penalty_tag_name | string | Ten tag |
| penalty_tag_description | string | Mo ta |

### 6.5 PENALTY_PENALTY_TAG

| Field | Type | Description |
|------|------|------------|
| penalty_uuid | FK | Phat |
| penalty_tag_id | FK | Penalty tag |

## 7. Cost System

### 7.1 COST

| Field | Type | Description |
|------|------|------------|
| cost_uuid | PK | ID |
| cost_name | string | Ten chi phi |
| paid_by_user_uuid | FK | Nguoi chi |
| amount | number | So tien |
| cost_paid_status | enum | Trang thai |
| debt | number | Cong no |
| created_by_user_uuid | FK | Nguoi tao |
| confirmed_by_user_uuid | FK | Nguoi duyet |
| cost_tag_id | FK | Nhan cost |

Enum `cost_paid_status`:
- SAVED
- APPROVED
- REJECTED

### 7.2 COST_TAG

| Field | Type | Description |
|------|------|------------|
| cost_tag_id | PK | ID |
| cost_tag_name | string | Ten |

## 8. File & Lecture

### 8.1 ONLINE_LECTURE

| Field | Type | Description |
|------|------|------------|
| lecture_uuid | PK | ID |
| week_uuid | FK | Tuan |
| grade_id | FK | Khoi |
| lecture_name | string | Ten |
| lecture_overview | string | Mo ta |
| lecture_link | string | Link |
| lecture_valid_from | date | Bat dau |
| lecture_valid_to | date | Ket thuc |

Notes:
- Hoc sinh chi xem duoc `ONLINE_LECTURE` thuoc `GRADE` cua minh
- Dieu kien truy cap hoc lieu cua hoc sinh:
  - `student_first_enroll_date` da ton tai
  - Co it nhat 1 `PERIOD`
  - Cua so truy cap = tu `student_first_enroll_date` den `estimate_expire_date` muon nhat trong cac `PERIOD`
- `ONLINE_LECTURE` duoc xem neu khoang `lecture_valid_from -> lecture_valid_to` overlap voi cua so truy cap cua hoc sinh

### 8.2 FILE

| Field | Type | Description |
|------|------|------------|
| file_uuid | PK | ID |
| file_name | string | Ten |
| grade_id | FK | Khoi |
| file_overview | string | Mo ta |
| chapter | string | Chuong |
| file_link | string | Link |
| file_valid_from | date | Bat dau |
| file_valid_to | date | Ket thuc |

Notes:
- Hoc sinh chi xem duoc `FILE` thuoc `GRADE` cua minh
- `FILE` duoc xem neu khoang `file_valid_from -> file_valid_to` overlap voi cua so truy cap cua hoc sinh

## Business Logic Summary

- STUDENT.debt = sum(PERIOD.debt)
- PERIOD_SETTING = template
- PERIOD = instance
- TIMETABLE_TEMPLATE = weekly schedule options
- EMPLOYEE_RA_TEMPLATE = weekly employee assignment options linked to timetable template
- LESSON = actual executed schedule snapshot
- LESSON_EMPLOYEE_ASSIGNMENT = employees pre-assigned to lesson
