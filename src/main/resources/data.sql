INSERT INTO roles (name, description, active, created_at, created_by)
SELECT 'STUDENT', 'Student role', 1, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'STUDENT');

INSERT INTO roles (name, description, active, created_at, created_by)
SELECT 'TEACHER', 'Teacher role', 1, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'TEACHER');

INSERT INTO roles (name, description, active, created_at, created_by)
SELECT 'MANAGER', 'Manager role', 1, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'MANAGER');

INSERT INTO roles (name, description, active, created_at, created_by)
SELECT 'TA', 'Teaching assistant role', 1, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'TA');

INSERT INTO roles (name, description, active, created_at, created_by)
SELECT 'COLAB_TEACHER', 'Collaborating teacher role', 1, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'COLAB_TEACHER');

INSERT INTO grades (grade_name, created_at, created_by)
SELECT 'K10', CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM grades WHERE grade_name = 'K10');

INSERT INTO grades (grade_name, created_at, created_by)
SELECT 'K11', CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM grades WHERE grade_name = 'K11');

INSERT INTO grades (grade_name, created_at, created_by)
SELECT 'K12', CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM grades WHERE grade_name = 'K12');

INSERT INTO grades (grade_name, created_at, created_by)
SELECT 'VDC', CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM grades WHERE grade_name = 'VDC');

INSERT INTO grades (grade_name, created_at, created_by)
SELECT 'DGNL', CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM grades WHERE grade_name = 'DGNL');

INSERT INTO lesson_types (lesson_type_uuid, lesson_type_name, lesson_time, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'Đại số', 90, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM lesson_types WHERE lesson_type_name = 'Đại số');

INSERT INTO lesson_types (lesson_type_uuid, lesson_type_name, lesson_time, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'Đại số 12', 195, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM lesson_types WHERE lesson_type_name = 'Đại số 12');

INSERT INTO lesson_types (lesson_type_uuid, lesson_type_name, lesson_time, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'Hình học', 90, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM lesson_types WHERE lesson_type_name = 'Hình học');

INSERT INTO lesson_types (lesson_type_uuid, lesson_type_name, lesson_time, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'DGNL', 240, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM lesson_types WHERE lesson_type_name = 'DGNL');

INSERT INTO lesson_types (lesson_type_uuid, lesson_type_name, lesson_time, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'VDC', 120, CURRENT_TIMESTAMP, 'system'
WHERE NOT EXISTS (SELECT 1 FROM lesson_types WHERE lesson_type_name = 'VDC');

INSERT INTO timetable_templates (timetable_template_uuid, timetable_template_name, grade_id, school_year, apply_from, active, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'K12-2026-DEFAULT', g.grade_id, 2026, '2026-01-01', 1, CURRENT_TIMESTAMP, 'system'
FROM grades g
WHERE g.grade_name = 'K12'
  AND NOT EXISTS (SELECT 1 FROM timetable_templates WHERE timetable_template_name = 'K12-2026-DEFAULT');

INSERT INTO timetable_templates (timetable_template_uuid, timetable_template_name, grade_id, school_year, apply_from, active, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'K11-2026-DEFAULT', g.grade_id, 2026, '2026-01-01', 1, CURRENT_TIMESTAMP, 'system'
FROM grades g
WHERE g.grade_name = 'K11'
  AND NOT EXISTS (SELECT 1 FROM timetable_templates WHERE timetable_template_name = 'K11-2026-DEFAULT');

INSERT INTO timetable_templates (timetable_template_uuid, timetable_template_name, grade_id, school_year, apply_from, active, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'K10-2026-DEFAULT', g.grade_id, 2026, '2026-01-01', 1, CURRENT_TIMESTAMP, 'system'
FROM grades g
WHERE g.grade_name = 'K10'
  AND NOT EXISTS (SELECT 1 FROM timetable_templates WHERE timetable_template_name = 'K10-2026-DEFAULT');

INSERT INTO timetable_templates (timetable_template_uuid, timetable_template_name, grade_id, school_year, apply_from, active, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'VDC-2026-DEFAULT', g.grade_id, 2026, '2026-01-01', 1, CURRENT_TIMESTAMP, 'system'
FROM grades g
WHERE g.grade_name = 'VDC'
  AND NOT EXISTS (SELECT 1 FROM timetable_templates WHERE timetable_template_name = 'VDC-2026-DEFAULT');

INSERT INTO timetable_templates (timetable_template_uuid, timetable_template_name, grade_id, school_year, apply_from, active, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), 'DGNL-2026-DEFAULT', g.grade_id, 2026, '2026-01-01', 1, CURRENT_TIMESTAMP, 'system'
FROM grades g
WHERE g.grade_name = 'DGNL'
  AND NOT EXISTS (SELECT 1 FROM timetable_templates WHERE timetable_template_name = 'DGNL-2026-DEFAULT');

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SUNDAY', '07:15:00', 1, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số 12'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SUNDAY'
      AND tti.start_time = '07:15:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'MONDAY', '17:45:00', 2, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số 12'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'MONDAY'
      AND tti.start_time = '17:45:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'TUESDAY', '17:45:00', 3, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số 12'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'TUESDAY'
      AND tti.start_time = '17:45:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'WEDNESDAY', '14:00:00', 4, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số 12'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'WEDNESDAY'
      AND tti.start_time = '14:00:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'THURSDAY', '15:00:00', 5, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'THURSDAY'
      AND tti.start_time = '15:00:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'THURSDAY', '19:30:00', 6, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'THURSDAY'
      AND tti.start_time = '19:30:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'FRIDAY', '17:45:00', 7, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'FRIDAY'
      AND tti.start_time = '17:45:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SATURDAY', '13:00:00', 8, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K12-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SATURDAY'
      AND tti.start_time = '13:00:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'WEDNESDAY', '19:30:00', 1, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số'
WHERE tt.timetable_template_name = 'K11-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'WEDNESDAY'
      AND tti.start_time = '19:30:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'THURSDAY', '17:45:00', 2, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số'
WHERE tt.timetable_template_name = 'K11-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'THURSDAY'
      AND tti.start_time = '17:45:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'FRIDAY', '19:30:00', 3, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K11-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'FRIDAY'
      AND tti.start_time = '19:30:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SATURDAY', '14:30:00', 4, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K11-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SATURDAY'
      AND tti.start_time = '14:30:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'WEDNESDAY', '17:45:00', 1, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số'
WHERE tt.timetable_template_name = 'K10-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'WEDNESDAY'
      AND tti.start_time = '17:45:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SUNDAY', '14:00:00', 2, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số'
WHERE tt.timetable_template_name = 'K10-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SUNDAY'
      AND tti.start_time = '14:00:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SUNDAY', '17:30:00', 3, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Đại số'
WHERE tt.timetable_template_name = 'K10-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SUNDAY'
      AND tti.start_time = '17:30:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SATURDAY', '16:15:00', 4, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K10-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SATURDAY'
      AND tti.start_time = '16:15:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SATURDAY', '18:00:00', 5, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'Hình học'
WHERE tt.timetable_template_name = 'K10-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SATURDAY'
      AND tti.start_time = '18:00:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SUNDAY', '10:30:00', 1, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'VDC'
WHERE tt.timetable_template_name = 'VDC-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SUNDAY'
      AND tti.start_time = '10:30:00'
  );

INSERT INTO timetable_template_items (timetable_template_item_uuid, timetable_template_uuid, lesson_type_uuid, day_of_week, start_time, sort_order, created_at, created_by)
SELECT UUID_TO_BIN(UUID()), tt.timetable_template_uuid, lt.lesson_type_uuid, 'SUNDAY', '13:00:00', 1, CURRENT_TIMESTAMP, 'system'
FROM timetable_templates tt
JOIN lesson_types lt ON lt.lesson_type_name = 'DGNL'
WHERE tt.timetable_template_name = 'DGNL-2026-DEFAULT'
  AND NOT EXISTS (
    SELECT 1 FROM timetable_template_items tti
    WHERE tti.timetable_template_uuid = tt.timetable_template_uuid
      AND tti.lesson_type_uuid = lt.lesson_type_uuid
      AND tti.day_of_week = 'SUNDAY'
      AND tti.start_time = '13:00:00'
  );
