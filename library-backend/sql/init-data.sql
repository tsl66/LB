-- ============================================================
-- 图书馆管理系统 - 初始数据
-- ============================================================
USE library_db;

-- 系统规则配置
INSERT INTO system_rule (rule_key, rule_value, description) VALUES
('MAX_BORROW_DAYS',       '30',   '最大借书天数'),
('MAX_BORROW_COUNT',      '10',   '最大借阅数量'),
('OVERDUE_FINE_PER_DAY',  '0.50', '逾期日罚金金额(元)'),
('MAX_RENEW_COUNT',       '2',    '续借次数上限'),
('RESERVATION_HOLD_DAYS', '7',    '预约保留天数'),
('DEFAULT_READER_QUOTA',  '10',   '读者默认借阅额度');

-- 默认HR管理员账号 (密码: admin123)
-- BCrypt hash for "admin123": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO staff_account (staff_id, name, role, login_account, password_hash, status) VALUES
('HR001', '系统管理员', 'HR', 'hr_admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE');

-- 默认图书分类
INSERT INTO category (category_name, description) VALUES
('文学', '中外文学作品'),
('计算机', '计算机科学与技术'),
('经济管理', '经济与管理学'),
('自然科学', '物理化学生物等'),
('社会科学', '政治法律哲学历史等'),
('工程技术', '各类工程技术'),
('语言', '语言学习与工具书'),
('艺术', '美术音乐设计等');

-- 测试数据 - 馆员账号
INSERT INTO staff_account (staff_id, name, role, login_account, password_hash, status) VALUES
('STAFF001', '张老师', 'STAFF', 'zhang', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
('STAFF002', '李老师', 'STAFF', 'li', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE');

-- 测试数据 - 读者 (密码: 123456, 与reader_id相同则默认为reader_id)
INSERT INTO reader (reader_id, name, gender, department, grade, phone, email, status, total_borrowed, current_borrowed, remaining_quota, register_date, expiry_date, password_hash) VALUES
('2024001', '王小明', '男', '软件工程学院', '大二', '13800001111', 'wang@example.com', 'NORMAL', 5, 2, 10, '2024-09-01', '2028-06-30', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('2024002', '李小红', '女', '计算机学院', '大三', '13800002222', 'li@example.com', 'NORMAL', 8, 1, 10, '2024-09-01', '2027-06-30', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('2024003', '赵小刚', '男', '电子工程学院', '大一', '13800003333', 'zhao@example.com', 'NORMAL', 0, 0, 10, '2024-09-01', '2028-06-30', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

-- 测试数据 - 图书SPU
INSERT INTO book_spu (isbn, title, subtitle, author, translator, publisher, publish_date, category_id, price, summary) VALUES
('978-7-111-42160-5', 'Java核心技术 卷I', '基础知识', 'Cay S. Horstmann', null, '机械工业出版社', '2018-01-01', 2, 119.00, 'Java编程经典教材'),
('978-7-115-42802-8', '数据库系统概论', null, '王珊', null, '高等教育出版社', '2019-05-01', 2, 49.00, '数据库原理经典教材'),
('978-7-02-000220-7', '红楼梦', null, '曹雪芹', null, '人民文学出版社', '1996-12-01', 1, 59.70, '中国古典四大名著之一'),
('978-7-5442-9117-3', '百年孤独', null, '加西亚·马尔克斯', '范晔', '南海出版公司', '2017-08-01', 1, 55.00, '魔幻现实主义文学代表作'),
('978-7-111-59971-4', '算法导论', '原书第3版', 'Thomas H. Cormen', '殷建平等', '机械工业出版社', '2019-01-01', 2, 128.00, '计算机算法经典教材');

-- 测试数据 - 图书SKU(实体书)
INSERT INTO book_sku (barcode, isbn, location_zone, location_shelf, purchase_price, purchase_date, status, borrow_count) VALUES
('SKU001', '978-7-111-42160-5', 'A区', 'A01-01', 119.00, '2024-01-15', 'AVAILABLE', 12),
('SKU002', '978-7-111-42160-5', 'A区', 'A01-02', 119.00, '2024-01-15', 'BORROWED', 8),
('SKU003', '978-7-115-42802-8', 'B区', 'B02-01', 49.00, '2024-02-01', 'AVAILABLE', 20),
('SKU004', '978-7-115-42802-8', 'B区', 'B02-02', 49.00, '2024-02-01', 'AVAILABLE', 15),
('SKU005', '978-7-02-000220-7', 'C区', 'C01-01', 59.70, '2023-09-01', 'BORROWED', 30),
('SKU006', '978-7-5442-9117-3', 'C区', 'C01-02', 55.00, '2024-03-01', 'AVAILABLE', 5),
('SKU007', '978-7-111-59971-4', 'A区', 'A03-01', 128.00, '2024-01-20', 'AVAILABLE', 18);

-- 测试数据 - 借阅记录
INSERT INTO borrow_record (reader_id, barcode, isbn, operator_id, borrow_time, due_date, status) VALUES
('2024001', 'SKU002', '978-7-111-42160-5', 'STAFF001', '2024-12-01 10:00:00', '2024-12-31', 'BORROWED'),
('2024001', 'SKU005', '978-7-02-000220-7', 'STAFF001', '2024-12-10 14:00:00', '2025-01-09', 'BORROWED'),
('2024002', 'SKU003', '978-7-115-42802-8', null, '2024-11-01 09:00:00', '2024-12-01', 'RETURNED');

-- 测试数据 - 公告
INSERT INTO announcement (title, content, publisher_id, target_group, status, create_time) VALUES
('图书馆寒假开放时间通知', '各位读者：\n图书馆寒假期间（1月20日-2月20日）开放时间为每天9:00-17:00，法定节假日闭馆。请各位读者提前做好借还书安排。\n\n图书馆管理部\n2024年12月', 'HR001', 'ALL', 'PUBLISHED', '2024-12-15 10:00:00'),
('新增数据库类图书公告', '图书馆新购入一批计算机类图书，包括《MySQL技术内幕》、《Redis设计与实现》等，欢迎同学们前来借阅。', 'STAFF001', 'ALL', 'PUBLISHED', '2024-12-10 14:00:00');
