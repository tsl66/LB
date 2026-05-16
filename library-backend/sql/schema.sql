-- ============================================================
-- 图书馆管理系统 - 数据库建表脚本
-- ============================================================
CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE library_db;

-- 1. 图书分类
CREATE TABLE category (
    category_id     INT             AUTO_INCREMENT PRIMARY KEY,
    category_name   VARCHAR(100)    NOT NULL UNIQUE,
    parent_id       INT             DEFAULT 0 COMMENT '父分类ID，0为顶级',
    description     VARCHAR(500),
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='图书分类表';

-- 2. 图书标准信息(SPU)
CREATE TABLE book_spu (
    isbn            VARCHAR(20)     PRIMARY KEY,
    title           VARCHAR(200)    NOT NULL,
    subtitle        VARCHAR(200),
    author          VARCHAR(100)    NOT NULL,
    translator      VARCHAR(100),
    publisher       VARCHAR(100)    NOT NULL,
    publish_date    DATE,
    category_id     INT             NOT NULL,
    price           DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    summary         TEXT,
    cover_url       VARCHAR(500),
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category (category_id)
) ENGINE=InnoDB COMMENT='图书标准信息表(SPU)';

-- 3. 馆藏实体信息(SKU)
CREATE TABLE book_sku (
    barcode         VARCHAR(30)     PRIMARY KEY COMMENT '实体书条码号',
    isbn            VARCHAR(20)     NOT NULL,
    location_zone   VARCHAR(50)     COMMENT '存放库区',
    location_shelf  VARCHAR(50)     COMMENT '存放架位',
    purchase_price  DECIMAL(10,2)   DEFAULT 0.00,
    purchase_date   DATE,
    status          VARCHAR(20)     NOT NULL DEFAULT 'AVAILABLE'
        COMMENT 'AVAILABLE|REFERENCE_ONLY|BORROWED|RESERVED|LOST_COMPENSATED|DAMAGED_PENDING|WITHDRAWN',
    borrow_count    INT             DEFAULT 0 COMMENT '累计借阅次数',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_isbn (isbn),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='馆藏实体信息表(SKU)';

-- 4. 读者档案
CREATE TABLE reader (
    reader_id       VARCHAR(20)     PRIMARY KEY COMMENT '校园卡号',
    name            VARCHAR(50)     NOT NULL,
    gender          VARCHAR(4)      COMMENT '男|女',
    department      VARCHAR(100)    COMMENT '院系',
    grade           VARCHAR(20)     COMMENT '年级',
    phone           VARCHAR(20),
    email           VARCHAR(100),
    status          VARCHAR(10)     NOT NULL DEFAULT 'NORMAL'
        COMMENT 'NORMAL|LOST|FROZEN|CANCELLED|OWED',
    total_borrowed  INT             DEFAULT 0 COMMENT '累计借书量',
    current_borrowed INT            DEFAULT 0 COMMENT '当前借书量',
    remaining_quota INT             DEFAULT 10 COMMENT '剩余借阅额度',
    register_date   DATE            NOT NULL DEFAULT (CURDATE()),
    expiry_date     DATE            COMMENT '有效期止',
    password_hash   VARCHAR(200)    NOT NULL DEFAULT '' COMMENT '登录密码哈希',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_department (department),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='读者档案表';

-- 5. 馆员账号
CREATE TABLE staff_account (
    staff_id        VARCHAR(20)     PRIMARY KEY COMMENT '工号',
    name            VARCHAR(50)     NOT NULL,
    role            VARCHAR(20)     NOT NULL COMMENT 'HR|STAFF',
    login_account   VARCHAR(50)     NOT NULL UNIQUE,
    password_hash   VARCHAR(200)    NOT NULL,
    permission_mask BIGINT          DEFAULT 0 COMMENT '权限位掩码(预留)',
    last_login      DATETIME,
    status          VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE|DISABLED|CANCELLED',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='馆员账号表';

-- 6. 借阅流水
CREATE TABLE borrow_record (
    borrow_id       BIGINT          AUTO_INCREMENT PRIMARY KEY,
    reader_id       VARCHAR(20)     NOT NULL,
    barcode         VARCHAR(30)     NOT NULL,
    isbn            VARCHAR(20)     NOT NULL COMMENT '冗余ISBN，方便查询',
    operator_id     VARCHAR(20)     COMMENT '操作馆员工号，自助借还为NULL',
    borrow_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    borrow_location VARCHAR(50)     COMMENT '借出地点',
    due_date        DATE            NOT NULL COMMENT '应还日期',
    return_date     DATETIME        COMMENT '实际归还日期',
    renew_count     INT             DEFAULT 0 COMMENT '续借次数',
    status          VARCHAR(20)     NOT NULL DEFAULT 'BORROWED'
        COMMENT 'BORROWED|RETURNED|OVERDUE|LOST',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_reader (reader_id),
    INDEX idx_barcode (barcode),
    INDEX idx_status (status),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB COMMENT='借阅流水表';

-- 7. 续借记录
CREATE TABLE renew_record (
    renew_id        BIGINT          AUTO_INCREMENT PRIMARY KEY,
    borrow_id       BIGINT          NOT NULL,
    reader_id       VARCHAR(20)     NOT NULL,
    apply_time      DATETIME        DEFAULT CURRENT_TIMESTAMP,
    extend_days     INT             NOT NULL COMMENT '延长天数',
    new_due_date    DATE            NOT NULL
) ENGINE=InnoDB COMMENT='续借记录表';

-- 8. 违章记录
CREATE TABLE violation_record (
    violation_id    BIGINT          AUTO_INCREMENT PRIMARY KEY,
    reader_id       VARCHAR(20)     NOT NULL,
    borrow_id       BIGINT          COMMENT '关联借阅流水',
    type            VARCHAR(20)     NOT NULL COMMENT 'OVERDUE|DAMAGED|SEVERE_TORN|LOST|STOLEN',
    detail          VARCHAR(500),
    status          VARCHAR(20)     DEFAULT 'PENDING' COMMENT 'PENDING|PAID|WAIVED',
    fine_amount     DECIMAL(10,2)   DEFAULT 0.00,
    paid_amount     DECIMAL(10,2)   DEFAULT 0.00,
    process_time    DATETIME,
    processor_id    VARCHAR(20)     COMMENT '处理人工号',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_reader (reader_id)
) ENGINE=InnoDB COMMENT='违章记录表';

-- 9. 公告信息
CREATE TABLE announcement (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(200)    NOT NULL,
    content         TEXT            NOT NULL,
    attachments     VARCHAR(1000)   COMMENT '附件地址，逗号分隔',
    publisher_id    VARCHAR(20)     NOT NULL COMMENT '发布人工号',
    target_group    VARCHAR(20)     DEFAULT 'ALL' COMMENT 'ALL|STAFF|READER',
    start_time      DATETIME,
    end_time        DATETIME,
    status          VARCHAR(10)     DEFAULT 'DRAFT' COMMENT 'DRAFT|PUBLISHED|WITHDRAWN',
    is_top          TINYINT(1)      DEFAULT 0 COMMENT '是否置顶',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB COMMENT='公告信息表';

-- 10. 系统操作日志
CREATE TABLE operation_log (
    log_id          BIGINT          AUTO_INCREMENT PRIMARY KEY,
    operator_id     VARCHAR(20)     NOT NULL COMMENT '操作人ID',
    operator_name   VARCHAR(50)     COMMENT '操作人姓名(冗余)',
    module_name     VARCHAR(50)     NOT NULL COMMENT '模块名称',
    action          VARCHAR(50)     NOT NULL COMMENT '操作动作',
    param_snapshot  TEXT            COMMENT '操作参数快照(JSON)',
    result          VARCHAR(10)     DEFAULT 'SUCCESS' COMMENT 'SUCCESS|FAIL',
    ip_address      VARCHAR(50),
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_operator (operator_id),
    INDEX idx_module (module_name),
    INDEX idx_time (create_time)
) ENGINE=InnoDB COMMENT='系统操作日志表';

-- 11. 系统规则配置
CREATE TABLE system_rule (
    rule_key        VARCHAR(50)     PRIMARY KEY COMMENT '规则键名',
    rule_value      VARCHAR(200)    NOT NULL COMMENT '规则设定值',
    description     VARCHAR(500)    COMMENT '规则描述',
    scope           VARCHAR(20)     DEFAULT 'GLOBAL' COMMENT '适用范围',
    last_modified   DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='系统规则配置表';

-- 12. 预约记录
CREATE TABLE reservation (
    reservation_id  BIGINT          AUTO_INCREMENT PRIMARY KEY,
    reader_id       VARCHAR(20)     NOT NULL,
    isbn            VARCHAR(20)     NOT NULL,
    apply_time      DATETIME        DEFAULT CURRENT_TIMESTAMP,
    deadline        DATE            NOT NULL COMMENT '预约截止日期',
    priority        INT             DEFAULT 0 COMMENT '预约优先级',
    status          VARCHAR(20)     DEFAULT 'WAITING' COMMENT 'WAITING|HOLDING|PICKED_UP|EXPIRED',
    remind_status   TINYINT(1)      DEFAULT 0
) ENGINE=InnoDB COMMENT='预约记录表';

-- 13. 还书核验
CREATE TABLE return_check (
    check_id        BIGINT          AUTO_INCREMENT PRIMARY KEY,
    borrow_id       BIGINT          NOT NULL,
    return_time     DATETIME        DEFAULT CURRENT_TIMESTAMP,
    condition_score INT             DEFAULT 10 COMMENT '完好度评分(1-10)',
    abnormal_note   VARCHAR(500)    COMMENT '异常说明'
) ENGINE=InnoDB COMMENT='还书核验表';
