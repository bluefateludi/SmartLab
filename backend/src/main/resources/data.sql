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

INSERT INTO lab (name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, status)
VALUES ('化学实验室', '理工楼C区1楼102室', '理工楼C区', 1, '102', 2, 20, '08:30', '18:00', '配备各类化学分析仪器，适用于化学实验教学与科研分析', 'open');

INSERT INTO lab (name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, status)
VALUES ('机械工程实验室', '工学楼1楼108室', '工学楼', 1, '108', 2, 15, '08:00', '20:00', '配备数控机床、材料试验机等精密机械设备，支持机械工程实验教学与制造实训', 'open');

-- 设备
INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('激光干涉仪', 'LI-2000', 'SN-OPT-001', '光学仪器', 1, 'available', '高精度激光干涉仪，用于光学测量实验', '海洋光学', '2024-03-15', 85000.00, '/uploads/equipment/equipment_1.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('光谱分析仪', 'SA-500', 'SN-OPT-002', '光学仪器', 1, 'available', '紫外可见光谱分析仪', '岛津', '2024-06-20', 120000.00, '/uploads/equipment/equipment_2.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('数字示波器', 'DSO-X3054A', 'SN-ELE-001', '电子设备', 2, 'available', '4通道500MHz数字示波器', '安捷伦', '2024-01-10', 35000.00, '/uploads/equipment/equipment_3.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('信号发生器', 'SG-3000', 'SN-ELE-002', '电子设备', 2, 'available', '多功能信号发生器，支持正弦/方波/三角波', '泰克', '2024-02-28', 18000.00, '/uploads/equipment/equipment_4.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('Cisco交换机', 'Catalyst 2960', 'SN-NET-001', '计算设备', 3, 'available', '24端口千兆以太网交换机', 'Cisco', '2023-09-01', 15000.00, '/uploads/equipment/equipment_5.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('HP服务器', 'ProLiant DL380', 'SN-NET-002', '计算设备', 3, 'maintenance', 'Intel Xeon处理器，64GB内存', 'HP', '2023-06-15', 45000.00, '/uploads/equipment/equipment_6.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('电子显微镜', 'EM-3000', 'SN-OPT-003', '光学仪器', 1, 'available', '高分辨率扫描电子显微镜，支持纳米级样品观测与元素分析', '蔡司', '2024-08-10', 250000.00, '/uploads/equipment/equipment_7.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('频谱分析仪', 'RSA-5000', 'SN-ELE-003', '电子设备', 2, 'available', '实时频谱分析仪，频率范围9kHz至6.5GHz，适用于无线通信与EMC测试', '罗德与施瓦茨', '2024-05-18', 95000.00, '/uploads/equipment/equipment_8.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('数字万用表', 'DMM7510', 'SN-ELE-004', '电子设备', 2, 'available', '高精度七位半数字万用表，支持触摸屏操作，适用于精密电子测量', '吉时利', '2024-07-22', 42000.00, '/uploads/equipment/equipment_9.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('3D打印机', 'Form 3+', 'SN-NET-003', '计算设备', 3, 'available', '高精度SLA光固化3D打印机，分辨率25微米，适用于快速原型制造', 'Formlabs', '2024-09-05', 28000.00, '/uploads/equipment/equipment_10.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('偏光显微镜', 'LV100ND', 'SN-OPT-004', '光学仪器', 1, 'available', '工业级偏光显微镜，支持明暗场观察，适用于材料科学与矿物学研究', '尼康', '2024-04-12', 68000.00, '/uploads/equipment/equipment_11.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('数据采集器', 'cDAQ-9174', 'SN-ELE-005', '电子设备', 2, 'available', '4槽USB数据采集机箱，支持多种传感器信号采集与实时分析', 'NI', '2024-10-15', 22000.00, '/uploads/equipment/equipment_12.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('旋转蒸发仪', 'R-300', 'SN-CHM-001', '化学仪器', 4, 'available', '高效旋转蒸发仪，适用于化学合成中的溶剂蒸馏与浓缩操作', '步琦(BUCHI)', '2024-09-15', 65000.00, '/uploads/equipment/equipment_13.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('气相色谱仪', 'GC-8890', 'SN-CHM-002', '化学仪器', 4, 'available', '高性能气相色谱仪，配备FID检测器，适用于有机化合物分离与定量分析', '安捷伦(Agilent)', '2024-11-20', 180000.00, '/uploads/equipment/equipment_14.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('分析天平', 'XPR226', 'SN-CHM-003', '化学仪器', 4, 'available', '微量分析天平，精度0.001mg，适用于高精度称量与定量分析实验', '梅特勒-托利多(Mettler Toledo)', '2025-01-10', 42000.00, '/uploads/equipment/equipment_15.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('酸度计', 'SevenExcellence S400', 'SN-CHM-004', '化学仪器', 4, 'available', '多参数台式酸度计，支持pH/mV/温度测量，适用于化学分析与水质检测', '梅特勒-托利多(Mettler Toledo)', '2025-03-05', 15000.00, '/uploads/equipment/equipment_16.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('数控铣床', 'Mini Mill 2', 'SN-MCH-001', '机械设备', 5, 'available', '紧凑型数控立式铣床，三轴联动，适用于精密零件加工与机械制造实训', '哈斯(HAAS)', '2024-06-18', 320000.00, '/uploads/equipment/equipment_17.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('万能材料试验机', '5969', 'SN-MCH-002', '机械设备', 5, 'available', '双立柱万能材料试验机，最大载荷50kN，适用于金属与非金属材料力学性能测试', '英斯特朗(Instron)', '2024-08-22', 250000.00, '/uploads/equipment/equipment_18.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('激光切割机', 'TruLaser 1030', 'SN-MCH-003', '机械设备', 5, 'available', '光纤激光切割机，切割精度±0.05mm，适用于薄板金属精密切割加工', '通快(TRUMPF)', '2025-02-10', 450000.00, '/uploads/equipment/equipment_19.jpg');

INSERT INTO equipment (name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES ('数控车床', 'CTX 350', 'SN-MCH-004', '机械设备', 5, 'in-use', '高性能数控车床，配备10工位刀塔，适用于轴类零件精密车削加工', '德玛吉森精机(DMG MORI)', '2024-04-30', 380000.00, '/uploads/equipment/equipment_20.jpg');

-- 预约规则
INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('默认规则', NULL, NULL, 'all', 4, 14, 24, 3, 0, 60, 1);

INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('教师优先规则', NULL, NULL, 'teacher', 8, 30, 12, 5, 10, 0, 1);

INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('光学实验室学生规则', NULL, 1, 'student', 3, 7, 48, 2, 5, 80, 1);

-- 预约数据
INSERT INTO reservation (user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, review_comment, created_at)
VALUES (3, 1, CURDATE(), '09:00', '11:00', '光学测量实验', 1, 'approved', 1, '同意', DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO reservation (user_id, equipment_id, date, start_time, end_time, purpose, participants, status, created_at)
VALUES (3, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00', '16:00', '电路信号测试', 1, 'pending', DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO reservation (user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, review_comment, created_at)
VALUES (4, 2, CURDATE(), '10:00', '12:00', '光谱分析实验', 2, 'rejected', 1, '时段冲突，请改期', DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO reservation (user_id, equipment_id, date, start_time, end_time, purpose, participants, status, created_at)
VALUES (4, 5, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00', '10:00', '网络配置实验', 1, 'cancelled', DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO reservation (user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, created_at)
VALUES (3, 4, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '13:00', '15:00', '信号波形分析', 1, 'completed', 1, DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 订单事件数据（通知来源）
-- 预约1的事件：student1(user_id=3)提交 -> admin审核通过
INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (1, 3, 'submit', '李同学', '提交预约申请', DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (1, 3, 'approve', '系统管理员', '同意', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 预约2的事件：student1(user_id=3)提交（未读）
INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (2, 3, 'submit', '李同学', '提交预约申请', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 预约3的事件：student2(user_id=4)提交 -> admin拒绝
INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (3, 4, 'submit', '王同学', '提交预约申请', DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (3, 4, 'reject', '系统管理员', '时段冲突，请改期', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 预约4的事件：student2(user_id=4)提交 -> student2取消（已读）
INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (4, 4, 'submit', '王同学', '提交预约申请', DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (4, 4, 'cancel', '王同学', '取消预约', DATE_SUB(NOW(), INTERVAL 3 DAY));

-- 预约5的事件：student1(user_id=3)提交 -> admin审核通过 -> 签到 -> 归还（全部已读）
INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (5, 3, 'submit', '李同学', '提交预约申请', DATE_SUB(NOW(), INTERVAL 5 DAY));

INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (5, 3, 'approve', '系统管理员', '同意', DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (5, 3, 'check-in', '李同学', '签到使用设备', DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO order_event (reservation_id, user_id, action, operator, comment, timestamp)
VALUES (5, 3, 'check-out', '李同学', '归还设备', NOW());

-- 管理员通知订阅示例（admin user_id=1）
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'submit', 1);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'approve', 1);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'reject', 1);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'modify', 0);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'cancel', 1);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'check-in', 0);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'check-out', 0);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'lock', 1);
INSERT INTO notification_subscription (user_id, event_type, enabled) VALUES (1, 'unlock', 1);

-- 通知投递示例（由 order_event 投递到 notification）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at, read_at)
VALUES (1, 3, 1, 'reservation', '预约已提交', '您提交了「激光干涉仪」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (2, 3, 1, 'review', '预约已通过', '您预约的「激光干涉仪」已通过审核。备注: 同意',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (3, 3, 2, 'reservation', '预约已提交', '您提交了「数字示波器」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (5, 4, 3, 'review', '预约被拒绝', '您预约的「光谱分析仪」被拒绝。备注: 时段冲突，请改期',
        DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 管理员订阅命中示例（action=approve/reject/submit）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (2, 1, 1, 'review', '系统管理员 通过了预约', '系统管理员 通过了「激光干涉仪」的预约审核。备注: 同意',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (5, 1, 3, 'review', '系统管理员 拒绝了预约', '系统管理员 拒绝了「光谱分析仪」的预约。备注: 时段冲突，请改期',
        DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 管理员 submit 通知（admin 订阅了 submit 事件）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (1, 1, 1, 'reservation', '李同学 提交了预约', '李同学 提交了「激光干涉仪」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (3, 1, 2, 'reservation', '李同学 提交了预约', '李同学 提交了「数字示波器」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (4, 1, 3, 'reservation', '王同学 提交了预约', '王同学 提交了「光谱分析仪」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (6, 1, 4, 'reservation', '王同学 提交了预约', '王同学 提交了「Cisco交换机」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (8, 1, 5, 'reservation', '李同学 提交了预约', '李同学 提交了「信号发生器」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 管理员 cancel 通知（admin 订阅了 cancel 事件）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (7, 1, 4, 'reservation', '王同学 取消了预约', '王同学 取消了「Cisco交换机」的预约。备注: 取消预约',
        DATE_SUB(NOW(), INTERVAL 3 DAY));
