-- ========================================
-- 初始化数据
-- ========================================

USE lab_reservation;

-- 管理员账号 (密码: admin123, BCrypt 加密)
INSERT INTO sys_user (username, password, real_name, email, phone, role, department, credit_score, status)
VALUES ('admin', '$2a$10$OCulbvPFsb9C7V.Qd/JXsehk9oWH1ZjK0BNyUllcR.ksXtFGFQldC', '系统管理员', 'admin@lab.edu.cn', '13800000001', 'admin', '信息中心', 100, 'active');

-- 教师账号 (密码: teacher123)
INSERT INTO sys_user (username, password, real_name, email, phone, role, department, credit_score, status)
VALUES ('teacher1', '$2a$10$OCulbvPFsb9C7V.Qd/JXsehk9oWH1ZjK0BNyUllcR.ksXtFGFQldC', '张教授', 'zhang@lab.edu.cn', '13800000002', 'teacher', '计算机科学与技术学院', 100, 'active');

-- 学生账号 (密码: student123)
INSERT INTO sys_user (username, password, real_name, email, phone, role, department, student_id, credit_score, status)
VALUES ('student1', '$2a$10$OCulbvPFsb9C7V.Qd/JXsehk9oWH1ZjK0BNyUllcR.ksXtFGFQldC', '李同学', 'li@stu.edu.cn', '13800000003', 'student', '计算机科学与技术学院', 'S20220101', 100, 'active');

INSERT INTO sys_user (username, password, real_name, email, phone, role, department, student_id, credit_score, status)
VALUES ('student2', '$2a$10$OCulbvPFsb9C7V.Qd/JXsehk9oWH1ZjK0BNyUllcR.ksXtFGFQldC', '王同学', 'wang@stu.edu.cn', '13800000004', 'student', '电子工程学院', 'S20220102', 95, 'active');

-- 实验室
INSERT INTO lab (name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, status)
VALUES ('光学实验室', '理工楼A区3楼301室', '理工楼A区', 3, '301', 2, 30, '08:00', '22:00', '配备各类光学仪器，适用于光学实验教学与科研', 'open');

INSERT INTO lab (name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, status)
VALUES ('电子工程实验室', '理工楼B区2楼205室', '理工楼B区', 2, '205', 2, 25, '08:00', '20:00', '配备示波器、信号发生器等电子测量设备', 'open');

INSERT INTO lab (name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, status)
VALUES ('计算机网络实验室', '信息楼4楼401室', '信息楼', 4, '401', 2, 40, '08:00', '22:00', '配备交换机、路由器等网络设备，支持网络实验教学', 'open');

-- 设备
INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value)
VALUES ('激光干涉仪', 'LI-2000', 'SN-OPT-001', '光学仪器', 1, 'available', '高精度激光干涉仪，用于光学测量实验', '海洋光学', '2024-03-15', 85000.00);

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value)
VALUES ('光谱分析仪', 'SA-500', 'SN-OPT-002', '光学仪器', 1, 'available', '紫外可见光谱分析仪', '岛津', '2024-06-20', 120000.00);

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value)
VALUES ('数字示波器', 'DSO-X3054A', 'SN-ELE-001', '电子设备', 2, 'available', '4通道500MHz数字示波器', '安捷伦', '2024-01-10', 35000.00);

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value)
VALUES ('信号发生器', 'SG-3000', 'SN-ELE-002', '电子设备', 2, 'available', '多功能信号发生器，支持正弦/方波/三角波', '泰克', '2024-02-28', 18000.00);

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value)
VALUES ('Cisco交换机', 'Catalyst 2960', 'SN-NET-001', '计算设备', 3, 'available', '24端口千兆以太网交换机', 'Cisco', '2023-09-01', 15000.00);

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value)
VALUES ('HP服务器', 'ProLiant DL380', 'SN-NET-002', '计算设备', 3, 'maintenance', 'Intel Xeon处理器，64GB内存', 'HP', '2023-06-15', 45000.00);

-- 预约规则
INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('默认规则', NULL, NULL, 'all', 240, 14, 24, 3, 0, 60, 1);

INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('教师优先规则', NULL, NULL, 'teacher', 480, 30, 12, 5, 10, 0, 1);

INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('光学实验室学生规则', NULL, 1, 'student', 180, 7, 48, 2, 5, 80, 1);
