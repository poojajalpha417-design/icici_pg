-- ============================================================
-- eYoga Payment Backend — MySQL Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS eyoga_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eyoga_db;

-- ── portals ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS portals (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    portal_name      VARCHAR(100) NOT NULL,
    pg_name          VARCHAR(50)  NOT NULL DEFAULT 'icici',
    currency_code    VARCHAR(10)  NOT NULL DEFAULT 'INR',
    currency_num     VARCHAR(10)  NOT NULL DEFAULT '356',
    success_url      VARCHAR(500) NOT NULL,
    fail_url         VARCHAR(500) NOT NULL,
    portal_success_url VARCHAR(500) NOT NULL,
    portal_fail_url  VARCHAR(500) NOT NULL,
    mandate          TINYINT(1)   NOT NULL DEFAULT 1,
    dsp              VARCHAR(100),
    dsp_url          VARCHAR(500),
    logo             VARCHAR(500),
    banner           VARCHAR(500),
    active           TINYINT(1)   NOT NULL DEFAULT 1,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── plans ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS plans (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    portal_id        BIGINT       NOT NULL,
    plan_code        VARCHAR(50)  NOT NULL,
    plan_name        VARCHAR(100) NOT NULL,
    amount           DECIMAL(10,2) NOT NULL,
    frequency_code   VARCHAR(10)  NOT NULL COMMENT 'WK=weekly, MT=monthly',
    validity_days    INT          NOT NULL,
    mandate_type     VARCHAR(20)  NOT NULL DEFAULT 'RECURRING',
    active           TINYINT(1)   NOT NULL DEFAULT 1,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_portal_plan (portal_id, plan_code),
    CONSTRAINT fk_plans_portal FOREIGN KEY (portal_id) REFERENCES portals(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── payment_transactions ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS payment_transactions (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    portal_id           BIGINT        NOT NULL,
    mobile              VARCHAR(15)   NOT NULL,
    click_id            VARCHAR(200),
    merchant_tran_id    VARCHAR(100)  NOT NULL,
    bill_number         VARCHAR(100),
    plan_code           VARCHAR(50)   NOT NULL,
    amount              DECIMAL(10,2) NOT NULL,
    status              VARCHAR(30)   NOT NULL DEFAULT 'INITIATED',
    icici_ref_id        VARCHAR(200),
    signed_qr_data      TEXT,
    payer_va            VARCHAR(200),
    payer_name          VARCHAR(200),
    payer_mobile        VARCHAR(15),
    bank_rrn            VARCHAR(100),
    response_code       VARCHAR(20),
    response_message    VARCHAR(500),
    raw_request_json    LONGTEXT,
    raw_response_json   LONGTEXT,
    created_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_merchant_tran_id (merchant_tran_id),
    INDEX idx_mobile (mobile),
    INDEX idx_status (status),
    CONSTRAINT fk_txn_portal FOREIGN KEY (portal_id) REFERENCES portals(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── mandates ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS mandates (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    payment_transaction_id  BIGINT       NOT NULL,
    mobile                  VARCHAR(15)  NOT NULL,
    merchant_tran_id        VARCHAR(100) NOT NULL,
    umn                     VARCHAR(300),
    mandate_status          VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    frequency_code          VARCHAR(10)  NOT NULL,
    debit_day               VARCHAR(10),
    debit_rule              VARCHAR(20)  DEFAULT 'ON_DEMAND',
    validity_start_date     DATE,
    validity_end_date       DATE,
    auto_execute            TINYINT(1)   NOT NULL DEFAULT 0,
    revokable               TINYINT(1)   NOT NULL DEFAULT 1,
    block_fund              TINYINT(1)   NOT NULL DEFAULT 0,
    last_execute_at         DATETIME,
    retry_count             INT          NOT NULL DEFAULT 0,
    created_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_mandate_merchant_tran (merchant_tran_id),
    INDEX idx_mandate_mobile (mobile),
    INDEX idx_mandate_umn (umn),
    CONSTRAINT fk_mandate_txn FOREIGN KEY (payment_transaction_id) REFERENCES payment_transactions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── subscriptions ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subscriptions (
    id                          BIGINT       NOT NULL AUTO_INCREMENT,
    mobile                      VARCHAR(15)  NOT NULL,
    portal_id                   BIGINT       NOT NULL,
    plan_code                   VARCHAR(50)  NOT NULL,
    amount                      DECIMAL(10,2) NOT NULL,
    start_date                  DATE         NOT NULL,
    end_date                    DATE         NOT NULL,
    status                      VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    mandate_id                  BIGINT,
    last_payment_transaction_id BIGINT,
    created_at                  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_sub_mobile (mobile),
    INDEX idx_sub_status (status),
    CONSTRAINT fk_sub_portal  FOREIGN KEY (portal_id)  REFERENCES portals(id),
    CONSTRAINT fk_sub_mandate FOREIGN KEY (mandate_id) REFERENCES mandates(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── callback_logs ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS callback_logs (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    merchant_tran_id     VARCHAR(100),
    txn_status           VARCHAR(30),
    umn                  VARCHAR(300),
    bank_rrn             VARCHAR(100),
    response_code        VARCHAR(20),
    response_description VARCHAR(500),
    raw_payload          LONGTEXT,
    created_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_cb_merchant_tran (merchant_tran_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── video_access_logs ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS video_access_logs (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    mobile          VARCHAR(15)  NOT NULL,
    video_id        VARCHAR(200) NOT NULL,
    access_granted  TINYINT(1)   NOT NULL DEFAULT 0,
    plan_code       VARCHAR(50),
    subscription_id BIGINT,
    accessed_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_val_mobile (mobile),
    INDEX idx_val_video (video_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
