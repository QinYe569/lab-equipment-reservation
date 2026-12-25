-- 实验室设备分时预约系统 建表脚本
-- 与 ER 图逐字段一致：users / laboratories / equipments / reservations

DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS equipments;
DROP TABLE IF EXISTS laboratories;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username   VARCHAR(50)  NOT NULL COMMENT '登录名',
    password   VARCHAR(100) NOT NULL COMMENT '登录密码（教学简化，明文存储）',
    nickname   VARCHAR(50)  NOT NULL COMMENT '昵称',
    role       VARCHAR(20)  NOT NULL COMMENT '角色：STUDENT / ADMIN',
    phone      VARCHAR(20)  NULL COMMENT '联系电话',
    avatar     VARCHAR(255) NULL COMMENT '头像相对路径',
    created_at DATETIME(6)  NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE laboratories (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '实验室主键',
    name        VARCHAR(100) NOT NULL COMMENT '实验室名称',
    location    VARCHAR(100) NOT NULL COMMENT '位置',
    capacity    INT          NOT NULL COMMENT '可容纳人数',
    description VARCHAR(500) NULL COMMENT '简介',
    created_at  DATETIME(6)  NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_laboratories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

CREATE TABLE equipments (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备主键',
    name        VARCHAR(100) NOT NULL COMMENT '设备名称',
    code        VARCHAR(50)  NOT NULL COMMENT '设备编号',
    status      VARCHAR(20)  NOT NULL COMMENT '状态：AVAILABLE / MAINTENANCE / RETIRED',
    description VARCHAR(500) NULL COMMENT '设备说明',
    image_path  VARCHAR(255) NULL COMMENT '图片相对路径 /uploads/xxx.png',
    lab_id      BIGINT       NOT NULL COMMENT '所属实验室',
    created_at  DATETIME(6)  NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_equipments_code (code),
    KEY idx_equipments_lab (lab_id),
    CONSTRAINT fk_equipments_lab FOREIGN KEY (lab_id) REFERENCES laboratories (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

CREATE TABLE reservations (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约主键',
    user_id      BIGINT       NOT NULL COMMENT '预约人',
    equipment_id BIGINT       NOT NULL COMMENT '预约设备',
    start_time   DATETIME(6)  NOT NULL COMMENT '开始时间',
    end_time     DATETIME(6)  NOT NULL COMMENT '结束时间',
    purpose      VARCHAR(255) NOT NULL COMMENT '用途说明',
    status       VARCHAR(20)  NOT NULL COMMENT '状态：PENDING / APPROVED / REJECTED / CANCELLED',
    created_at   DATETIME(6)  NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_reservations_user (user_id),
    KEY idx_reservations_equipment (equipment_id),
    CONSTRAINT fk_reservations_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reservations_equipment FOREIGN KEY (equipment_id) REFERENCES equipments (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';
