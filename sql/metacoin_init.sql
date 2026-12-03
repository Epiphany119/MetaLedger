-- ============================================================
-- 项目一：MetaCoin 以太坊基础通证系统 - MySQL 8.0 初始化脚本
-- 数据库：metacoin_db
-- ============================================================

CREATE DATABASE IF NOT EXISTS metacoin_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE metacoin_db;

-- 1. 链上交易记录表（持久化交易摘要、区块信息、Gas 与链下备注）
CREATE TABLE IF NOT EXISTS token_transaction (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    tx_hash         VARCHAR(66)     NOT NULL COMMENT '以太坊交易哈希',
    from_address    VARCHAR(42)     NOT NULL COMMENT '发送方地址（小写）',
    to_address      VARCHAR(42)     NOT NULL COMMENT '接收方地址（小写）',
    amount          DECIMAL(36, 18) NOT NULL COMMENT '转账数量（MTC）',
    gas_used        BIGINT          NOT NULL DEFAULT 0 COMMENT '实际消耗 Gas',
    gas_price_gwei  DECIMAL(20, 9)  NOT NULL DEFAULT 0 COMMENT 'Gas 单价（Gwei）',
    block_number    BIGINT          NOT NULL DEFAULT 0 COMMENT '确认区块号',
    status          VARCHAR(20)     NOT NULL DEFAULT 'CONFIRMED' COMMENT '状态：CONFIRMED / FAILED / PENDING',
    tx_type         VARCHAR(20)     NOT NULL DEFAULT 'TRANSFER' COMMENT '类型：TRANSFER / MINT / BURN',
    remark          VARCHAR(255)    DEFAULT NULL COMMENT '链下业务备注',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tx_hash (tx_hash),
    KEY idx_from_address (from_address),
    KEY idx_to_address (to_address),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='MetaCoin 链上交易记录表';

-- 2. 常用地址簿表
CREATE TABLE IF NOT EXISTS address_book (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    owner_address   VARCHAR(42)     NOT NULL DEFAULT 'GLOBAL' COMMENT '所属钱包地址（GLOBAL 为全局共享）',
    label           VARCHAR(64)     NOT NULL COMMENT '地址别名',
    wallet_address  VARCHAR(42)     NOT NULL COMMENT '收款以太坊地址',
    note            VARCHAR(255)    DEFAULT NULL COMMENT '备注说明',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_owner_address (owner_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='常用收款地址簿表';

-- 3. 钱包账户余额缓存表
CREATE TABLE IF NOT EXISTS wallet_account (
    id                  BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    wallet_address      VARCHAR(42)     NOT NULL COMMENT '钱包地址（小写）',
    nickname            VARCHAR(64)     DEFAULT NULL COMMENT '账户昵称',
    last_known_balance  DECIMAL(36, 18) NOT NULL DEFAULT 0 COMMENT '最近同步的 MTC 余额',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后同步时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_wallet_address (wallet_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='钱包账户缓存表';

-- 插入两条默认演示地址簿数据（可在前端自由增删）
INSERT INTO address_book (owner_address, label, wallet_address, note)
SELECT 'GLOBAL', '测试接收账户 A（示例）', '0x70997970C51812dc3A010C7d01b50e0d17dc79C8', '可替换为你的 Ganache 第 2 个账户地址'
WHERE NOT EXISTS (SELECT 1 FROM address_book WHERE label = '测试接收账户 A（示例）');

INSERT INTO address_book (owner_address, label, wallet_address, note)
SELECT 'GLOBAL', '测试接收账户 B（示例）', '0x3C44CdDdB6a900fa2b585dd299e03d12FA4293BC', '可替换为你的 Ganache 第 3 个账户地址'
WHERE NOT EXISTS (SELECT 1 FROM address_book WHERE label = '测试接收账户 B（示例）');
