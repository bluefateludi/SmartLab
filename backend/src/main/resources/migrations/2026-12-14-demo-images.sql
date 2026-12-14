-- 在已有 SmartLab 演示库中补齐配图。仅匹配原有记录，保留自行上传的图片。
USE lab_reservation;
START TRANSACTION;

UPDATE equipment
SET image = CONCAT('/images/equipment/', serial_number, '.webp')
WHERE (image IS NULL OR TRIM(image) = '')
  AND (id, serial_number) IN (
    (1, 'SN-OPT-001'),
    (2, 'SN-OPT-002'),
    (3, 'SN-ELE-001'),
    (4, 'SN-ELE-002'),
    (5, 'SN-NET-001'),
    (6, 'SN-NET-002'),
    (7, 'SN-OPT-003'),
    (8, 'SN-ELE-003'),
    (9, 'SN-ELE-004'),
    (10, 'SN-NET-003'),
    (11, 'SN-OPT-004'),
    (12, 'SN-ELE-005'),
    (13, 'SN-CHM-001'),
    (14, 'SN-CHM-002'),
    (15, 'SN-CHM-003'),
    (16, 'SN-CHM-004'),
    (17, 'SN-MCH-001'),
    (18, 'SN-MCH-002'),
    (19, 'SN-MCH-003'),
    (20, 'SN-MCH-004')
  );

UPDATE lab
SET image = CASE
    WHEN id = 1 AND name = '光电测量实验室' THEN '/images/labs/optics.webp'
    WHEN id = 2 AND name = '电子系统实验室' THEN '/images/labs/electronics.webp'
    WHEN id = 3 AND name = '网络与创客实验室' THEN '/images/labs/network.webp'
    WHEN id = 4 AND name = '分析化学实验室' THEN '/images/labs/chemistry.webp'
    WHEN id = 5 AND name = '智能制造实训室' THEN '/images/labs/manufacturing.webp'
    ELSE image
END
WHERE id BETWEEN 1 AND 5 AND (image IS NULL OR TRIM(image) = '');

COMMIT;
