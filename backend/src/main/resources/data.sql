-- ========================================
-- 智约实验室 SmartLab · 课程演示数据（仅限空库，账号与联系方式均为虚构）
-- ========================================

USE lab_reservation;

-- 仅在首次初始化时执行，固定被其他表引用的演示 ID。
START TRANSACTION;

-- 管理员账号 (密码: admin123, BCrypt 加密)
INSERT INTO sys_user (id, username, password, real_name, email, phone, role, department, credit_score, status)
VALUES (1, 'admin', '$2a$10$OCulbvPFsb9C7V.Qd/JXsehk9oWH1ZjK0BNyUllcR.ksXtFGFQldC', '智约管理员', 'admin@smartlab.example', '00000001001', 'admin', '实验教学中心', 100, 'active');

-- 教师账号 (密码: teacher123)
INSERT INTO sys_user (id, username, password, real_name, email, phone, role, department, credit_score, status)
VALUES (2, 'teacher1', '$2a$10$8FTZQQoHesMygjNXUKsQFu5Zhyx1152LG7dIjswl89ZseXAUswW16', '陈知远', 'teacher1@smartlab.example', '00000001002', 'teacher', '智能工程学院', 100, 'active');

-- 学生账号 (密码: student123)
INSERT INTO sys_user (id, username, password, real_name, email, phone, role, department, student_id, credit_score, status)
VALUES (3, 'student1', '$2a$10$Y8M5lncSTPX2yQ6ZRILS7O.v/e2rcx571gaOlCHYU8nqDhoyKacp.', '林晓禾', 'student1@smartlab.example', '00000001003', 'student', '智能工程学院', 'SL2025001', 100, 'active');

INSERT INTO sys_user (id, username, password, real_name, email, phone, role, department, student_id, credit_score, status)
VALUES (4, 'student2', '$2a$10$xI5pg4eTmCQz6xaeF14c/u5t3bDOeFFvi7q95GidjP.1P13N4Dkq2', '周亦航', 'student2@smartlab.example', '00000001004', 'student', '电子与信息学院', 'SL2025002', 95, 'active');

-- 实验室
INSERT INTO lab (id, name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, image, status)
VALUES (1, '光电测量实验室', '知行楼东区3楼301室', '知行楼东区', 3, '301', 2, 30, '08:00', '22:00', '配备各类光学仪器，适用于光学实验教学与科研', '/images/labs/optics.webp', 'open');

INSERT INTO lab (id, name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, image, status)
VALUES (2, '电子系统实验室', '知行楼西区2楼205室', '知行楼西区', 2, '205', 2, 25, '08:00', '20:00', '配备示波器、函数信号发生器等电子测量设备', '/images/labs/electronics.webp', 'open');

INSERT INTO lab (id, name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, image, status)
VALUES (3, '网络与创客实验室', '明理楼4楼401室', '明理楼', 4, '401', 2, 40, '08:00', '22:00', '配备交换机、路由器等网络设备，支持网络实验教学', '/images/labs/network.webp', 'open');

INSERT INTO lab (id, name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, image, status)
VALUES (4, '分析化学实验室', '求真楼1楼102室', '求真楼', 1, '102', 2, 20, '08:30', '18:00', '配备各类化学分析仪器，适用于化学实验教学与科研分析', '/images/labs/chemistry.webp', 'open');

INSERT INTO lab (id, name, location, building, floor, room_number, manager_id, capacity, open_time, close_time, description, image, status)
VALUES (5, '智能制造实训室', '工程实训中心1楼108室', '工程实训中心', 1, '108', 2, 15, '08:00', '20:00', '配备数控机床、材料试验机等精密机械设备，支持机械工程实验教学与制造实训', '/images/labs/manufacturing.webp', 'open');

-- 设备
INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (1, '精密激光干涉仪', 'LI-2000', 'SN-OPT-001', '光学仪器', 1, 'available', '高精度激光干涉仪，用于迈克耳孙干涉条纹观测', '海洋光学', '2024-03-15', 85000.00, '/images/equipment/SN-OPT-001.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (2, '光谱分析仪', 'SA-500', 'SN-OPT-002', '光学仪器', 1, 'available', '紫外可见光谱分析仪', '岛津', '2024-06-20', 120000.00, '/images/equipment/SN-OPT-002.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (3, '四通道数字示波器', 'DSO-X3054A', 'SN-ELE-001', '电子设备', 2, 'available', '500 MHz 四通道数字示波器', '安捷伦', '2024-01-10', 35000.00, '/images/equipment/SN-ELE-001.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (4, '函数信号发生器', 'SG-3000', 'SN-ELE-002', '电子设备', 2, 'available', '多功能函数信号发生器，支持正弦/方波/三角波', '泰克', '2024-02-28', 18000.00, '/images/equipment/SN-ELE-002.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (5, '网络实验交换机', 'Catalyst 2960', 'SN-NET-001', '计算设备', 3, 'available', '24端口千兆以太网交换机', 'Cisco', '2023-09-01', 15000.00, '/images/equipment/SN-NET-001.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (6, '机架式计算服务器', 'ProLiant DL380', 'SN-NET-002', '计算设备', 3, 'maintenance', 'Intel Xeon处理器，64GB内存', 'HP', '2023-06-15', 45000.00, '/images/equipment/SN-NET-002.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (7, '电子显微镜', 'EM-3000', 'SN-OPT-003', '光学仪器', 1, 'available', '高分辨率扫描电子显微镜，支持纳米级样品观测与元素分析', '蔡司', '2024-08-10', 250000.00, '/images/equipment/SN-OPT-003.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (8, '频谱分析仪', 'RSA-5000', 'SN-ELE-003', '电子设备', 2, 'available', '实时频谱分析仪，频率范围9kHz至6.5GHz，适用于无线通信与EMC测试', '罗德与施瓦茨', '2024-05-18', 95000.00, '/images/equipment/SN-ELE-003.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (9, '数字万用表', 'DMM7510', 'SN-ELE-004', '电子设备', 2, 'available', '高精度七位半数字万用表，支持触摸屏操作，适用于精密电子测量', '吉时利', '2024-07-22', 42000.00, '/images/equipment/SN-ELE-004.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (10, '光固化 3D 打印机', 'Form 3+', 'SN-NET-003', '计算设备', 3, 'available', '高精度SLA光固化光固化 3D 打印机，分辨率25微米，适用于快速原型制造', 'Formlabs', '2024-09-05', 28000.00, '/images/equipment/SN-NET-003.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (11, '偏光显微镜', 'LV100ND', 'SN-OPT-004', '光学仪器', 1, 'available', '工业级偏光显微镜，支持明暗场观察，适用于材料科学与矿物学研究', '尼康', '2024-04-12', 68000.00, '/images/equipment/SN-OPT-004.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (12, '数据采集器', 'cDAQ-9174', 'SN-ELE-005', '电子设备', 2, 'available', '4槽USB数据采集机箱，支持多种传感器信号采集与实时分析', 'NI', '2024-10-15', 22000.00, '/images/equipment/SN-ELE-005.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (13, '旋转蒸发仪', 'R-300', 'SN-CHM-001', '化学仪器', 4, 'available', '高效旋转蒸发仪，适用于化学合成中的溶剂蒸馏与浓缩操作', '步琦(BUCHI)', '2024-09-15', 65000.00, '/images/equipment/SN-CHM-001.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (14, '气相色谱仪', 'GC-8890', 'SN-CHM-002', '化学仪器', 4, 'available', '高性能气相色谱仪，配备FID检测器，适用于有机化合物分离与定量分析', '安捷伦(Agilent)', '2024-11-20', 180000.00, '/images/equipment/SN-CHM-002.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (15, '分析天平', 'XPR226', 'SN-CHM-003', '化学仪器', 4, 'available', '微量分析天平，精度0.001mg，适用于高精度称量与定量分析实验', '梅特勒-托利多(Mettler Toledo)', '2025-01-10', 42000.00, '/images/equipment/SN-CHM-003.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (16, '酸度计', 'SevenExcellence S400', 'SN-CHM-004', '化学仪器', 4, 'available', '多参数台式酸度计，支持pH/mV/温度测量，适用于化学分析与水质检测', '梅特勒-托利多(Mettler Toledo)', '2025-03-05', 15000.00, '/images/equipment/SN-CHM-004.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (17, '数控铣床', 'Mini Mill 2', 'SN-MCH-001', '机械设备', 5, 'available', '紧凑型数控立式铣床，三轴联动，适用于精密零件加工与机械制造实训', '哈斯(HAAS)', '2024-06-18', 320000.00, '/images/equipment/SN-MCH-001.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (18, '万能材料试验机', '5969', 'SN-MCH-002', '机械设备', 5, 'available', '双立柱万能材料试验机，最大载荷50kN，适用于金属与非金属材料力学性能测试', '英斯特朗(Instron)', '2024-08-22', 250000.00, '/images/equipment/SN-MCH-002.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (19, '激光切割机', 'TruLaser 1030', 'SN-MCH-003', '机械设备', 5, 'available', '光纤激光切割机，切割精度±0.05mm，适用于薄板金属精密切割加工', '通快(TRUMPF)', '2025-02-10', 450000.00, '/images/equipment/SN-MCH-003.webp');

INSERT INTO equipment (id, name, model, serial_number, category, lab_id, status, description, manufacturer, purchase_date, value, image)
VALUES (20, '数控车床', 'CTX 350', 'SN-MCH-004', '机械设备', 5, 'available', '高性能数控车床，配备10工位刀塔，适用于轴类零件精密车削加工', '德玛吉森精机(DMG MORI)', '2024-04-30', 380000.00, '/images/equipment/SN-MCH-004.webp');

-- 预约规则
INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('默认规则', NULL, NULL, 'all', 4, 14, 24, 3, 0, 60, 1);

INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('教师优先规则', NULL, NULL, 'teacher', 8, 30, 12, 5, 10, 0, 1);

INSERT INTO reservation_rule (name, equipment_id, lab_id, target_role, max_duration, max_advance_days, min_cancel_hours, max_active_reservations, priority, min_credit_score, enabled)
VALUES ('光电测量实验室学生规则', NULL, 1, 'student', 3, 7, 48, 2, 5, 80, 1);

-- 预约数据
INSERT INTO reservation (id, user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, review_comment, created_at)
VALUES (1, 3, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00', '11:00', '迈克耳孙干涉条纹观测', 1, 'approved', 1, '同意', DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO reservation (id, user_id, equipment_id, date, start_time, end_time, purpose, participants, status, created_at)
VALUES (2, 3, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00', '16:00', 'RC 滤波电路波形测量', 1, 'pending', DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO reservation (id, user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, review_comment, created_at)
VALUES (3, 4, 2, CURDATE(), '10:00', '12:00', '可见光谱与波长标定', 2, 'rejected', 1, '时段冲突，请改期', DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO reservation (id, user_id, equipment_id, date, start_time, end_time, purpose, participants, status, created_at)
VALUES (4, 4, 5, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00', '10:00', '校园网 VLAN 划分实训', 1, 'cancelled', DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO reservation (id, user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, created_at)
VALUES (5, 3, 4, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '13:00', '15:00', '正弦波与方波输出对比', 1, 'completed', 1, DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 教师预约与学生的历史使用记录
INSERT INTO reservation (id, user_id, equipment_id, date, start_time, end_time, purpose, participants, status, reviewer_id, review_comment, created_at)
VALUES
    (6, 2, 12, CURDATE() + INTERVAL 2 DAY, '09:00', '11:00', '传感器采样与标定', 4, 'pending', NULL, NULL, NOW()),
    (7, 2, 15, CURDATE() + INTERVAL 3 DAY, '10:00', '12:00', '样品称量示范', 3, 'approved', 1, '同意', NOW() - INTERVAL 1 DAY),
    (8, 4, 11, CURDATE() - INTERVAL 3 DAY, '10:00', '12:00', '岩石薄片偏光观察', 2, 'completed', 1, '同意', NOW() - INTERVAL 6 DAY);

INSERT INTO usage_record (reservation_id, equipment_id, user_id, check_in_time, check_out_time, actual_usage, `condition`, remark, created_at)
VALUES
    (5, 4, 3, TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '13:00:00'), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:00:00'), '2小时', 'normal', '波形采集完成', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '13:00:00')),
    (8, 11, 4, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:15:00'), '2小时15分钟', 'normal', '归还延迟 15 分钟', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '10:00:00'));

-- 管理员手动调整的演示记录，周亦航的信用分从 100 变为 95。
INSERT INTO credit_record (user_id, `change`, reason, created_at)
VALUES (4, -5, '偏光显微镜延迟归还，管理员调整', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:20:00'));

-- 订单事件数据（通知来源）
-- 预约1的事件：student1(user_id=3)提交 -> admin审核通过
INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (1, 1, 3, 'submit', '林晓禾', '提交预约申请', DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (2, 1, 3, 'approve', '智约管理员', '同意', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 预约2的事件：student1(user_id=3)提交（未读）
INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (3, 2, 3, 'submit', '林晓禾', '提交预约申请', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 预约3的事件：student2(user_id=4)提交 -> admin拒绝
INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (4, 3, 4, 'submit', '周亦航', '提交预约申请', DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (5, 3, 4, 'reject', '智约管理员', '时段冲突，请改期', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 预约4的事件：student2(user_id=4)提交 -> student2取消（已读）
INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (6, 4, 4, 'submit', '周亦航', '提交预约申请', DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (7, 4, 4, 'cancel', '周亦航', '取消预约', DATE_SUB(NOW(), INTERVAL 3 DAY));

-- 预约5的事件：student1(user_id=3)提交 -> admin审核通过 -> 签到 -> 归还（全部已读）
INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (8, 5, 3, 'submit', '林晓禾', '提交预约申请', DATE_SUB(NOW(), INTERVAL 5 DAY));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (9, 5, 3, 'approve', '智约管理员', '同意', DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (10, 5, 3, 'check-in', '林晓禾', '签到使用设备', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '13:00:00'));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES (11, 5, 3, 'check-out', '林晓禾', '归还设备', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:00:00'));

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
VALUES (1, 3, 1, 'reservation', '预约已提交', '您提交了「精密激光干涉仪」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (2, 3, 1, 'review', '预约已通过', '您预约的「精密激光干涉仪」已通过审核。备注: 同意',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (3, 3, 2, 'reservation', '预约已提交', '您提交了「四通道数字示波器」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (5, 4, 3, 'review', '预约被拒绝', '您预约的「光谱分析仪」被拒绝。备注: 时段冲突，请改期',
        DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 管理员订阅命中示例（action=approve/reject/submit）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (2, 1, 1, 'review', '智约管理员 通过了预约', '智约管理员 通过了「精密激光干涉仪」的预约审核。备注: 同意',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (5, 1, 3, 'review', '智约管理员 拒绝了预约', '智约管理员 拒绝了「光谱分析仪」的预约。备注: 时段冲突，请改期',
        DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 管理员 submit 通知（admin 订阅了 submit 事件）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (1, 1, 1, 'reservation', '林晓禾 提交了预约', '林晓禾 提交了「精密激光干涉仪」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (3, 1, 2, 'reservation', '林晓禾 提交了预约', '林晓禾 提交了「四通道数字示波器」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (4, 1, 3, 'reservation', '周亦航 提交了预约', '周亦航 提交了「光谱分析仪」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (6, 1, 4, 'reservation', '周亦航 提交了预约', '周亦航 提交了「网络实验交换机」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (8, 1, 5, 'reservation', '林晓禾 提交了预约', '林晓禾 提交了「函数信号发生器」的预约申请。备注: 提交预约申请',
        DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 管理员 cancel 通知（admin 订阅了 cancel 事件）
INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES (7, 1, 4, 'reservation', '周亦航 取消了预约', '周亦航 取消了「网络实验交换机」的预约。备注: 取消预约',
        DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO order_event (id, reservation_id, user_id, action, operator, comment, timestamp)
VALUES
    (12, 6, 2, 'submit', '陈知远', '提交预约申请', NOW()),
    (13, 7, 2, 'submit', '陈知远', '提交预约申请', NOW() - INTERVAL 1 DAY),
    (14, 7, 2, 'approve', '智约管理员', '同意', NOW() - INTERVAL 12 HOUR),
    (15, 8, 4, 'submit', '周亦航', '提交预约申请', NOW() - INTERVAL 6 DAY),
    (16, 8, 4, 'approve', '智约管理员', '同意', NOW() - INTERVAL 5 DAY),
    (17, 8, 4, 'check-in', '周亦航', '签到使用设备', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '10:00:00')),
    (18, 8, 4, 'check-out', '周亦航', '归还设备', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:15:00'));

INSERT INTO notification (event_id, user_id, reservation_id, type, title, content, created_at)
VALUES
    (12, 1, 6, 'reservation', '陈知远 提交了预约', '陈知远提交了数据采集器的预约申请，请审核。', NOW()),
    (12, 2, 6, 'reservation', '预约已提交', '数据采集器的预约申请已提交。', NOW()),
    (14, 2, 7, 'review', '预约已通过', '分析天平的预约申请已通过审核。', NOW() - INTERVAL 12 HOUR),
    (18, 4, 8, 'usage', '设备已归还', '偏光显微镜已归还，使用记录已更新。', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:15:00'));

COMMIT;
