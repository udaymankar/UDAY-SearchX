-- ============================================================
--  UDAY SearchX — MySQL 8 Schema
--  Database: udaysearchx
--  Engine:   InnoDB
--  Charset:  utf8mb4 / utf8mb4_unicode_ci
--
--  Table creation order (respects FK dependencies):
--    1. users
--    2. categories
--    3. documents
--    4. keywords
--    5. document_keywords  (junction)
--    6. document_categories (junction)
--    7. bookmarks
--    8. search_history
--    9. analytics
--   10. notifications
-- ============================================================

CREATE DATABASE IF NOT EXISTS udaysearchx
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE udaysearchx;

-- ============================================================
--  1. users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id         BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT,
    username        VARCHAR(50)         NOT NULL,
    email           VARCHAR(150)        NOT NULL,
    password_hash   VARCHAR(255)        NOT NULL,
    role            ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',
    is_active       TINYINT(1)          NOT NULL DEFAULT 1,
    profile_picture VARCHAR(255)                 DEFAULT NULL,
    created_at      DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP
                                                 ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_users                PRIMARY KEY (user_id),
    CONSTRAINT uq_users_username       UNIQUE      (username),
    CONSTRAINT uq_users_email          UNIQUE      (email)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Registered user accounts — both ADMIN and USER roles';

-- Indexes
CREATE INDEX idx_users_role      ON users (role);
CREATE INDEX idx_users_is_active ON users (is_active);


-- ============================================================
--  2. categories
--     Self-referencing hierarchy (parent → children).
--     FK to self added via ALTER TABLE after creation.
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    category_id        INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    name               VARCHAR(100)  NOT NULL,
    description        TEXT                   DEFAULT NULL,
    parent_category_id INT UNSIGNED           DEFAULT NULL,
    created_at         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_categories       PRIMARY KEY (category_id),
    CONSTRAINT uq_categories_name  UNIQUE      (name)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Hierarchical document categories (supports parent–child nesting)';

-- Self-referencing FK (added after table exists)
ALTER TABLE categories
    ADD CONSTRAINT fk_categories_parent
        FOREIGN KEY (parent_category_id)
        REFERENCES categories (category_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE;

-- Index
CREATE INDEX idx_categories_parent_id ON categories (parent_category_id);


-- ============================================================
--  3. documents
-- ============================================================
CREATE TABLE IF NOT EXISTS documents (
    document_id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id           BIGINT UNSIGNED NOT NULL,
    title             VARCHAR(255)    NOT NULL,
    original_filename VARCHAR(255)    NOT NULL,
    stored_filename   VARCHAR(255)    NOT NULL,
    file_type         VARCHAR(100)    NOT NULL COMMENT 'MIME type',
    file_size         BIGINT UNSIGNED NOT NULL COMMENT 'Size in bytes',
    upload_path       TEXT            NOT NULL COMMENT 'Absolute path on server disk',
    status            ENUM('PENDING','INDEXED','FAILED')
                                      NOT NULL DEFAULT 'PENDING',
    is_public         TINYINT(1)      NOT NULL DEFAULT 0,
    upload_date       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
                                               ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_documents  PRIMARY KEY (document_id),
    CONSTRAINT fk_docs_user  FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Uploaded document metadata; file content stored on disk';

-- Indexes
CREATE INDEX idx_docs_user_id    ON documents (user_id);
CREATE INDEX idx_docs_status     ON documents (status);
CREATE INDEX idx_docs_file_type  ON documents (file_type);
CREATE INDEX idx_docs_upload_date ON documents (upload_date DESC);
CREATE INDEX idx_docs_user_status ON documents (user_id, status);

-- Full-text index on title for direct title searches
CREATE FULLTEXT INDEX ft_docs_title ON documents (title);


-- ============================================================
--  4. keywords
-- ============================================================
CREATE TABLE IF NOT EXISTS keywords (
    keyword_id   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    keyword_text VARCHAR(100)    NOT NULL,
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_keywords          PRIMARY KEY (keyword_id),
    CONSTRAINT uq_keywords_text     UNIQUE      (keyword_text)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Normalised keyword dictionary extracted from document content';

-- Full-text index for keyword matching
CREATE FULLTEXT INDEX ft_keywords_text ON keywords (keyword_text);


-- ============================================================
--  5. document_keywords  (M:N junction)
-- ============================================================
CREATE TABLE IF NOT EXISTS document_keywords (
    document_id     BIGINT UNSIGNED NOT NULL,
    keyword_id      BIGINT UNSIGNED NOT NULL,
    frequency       INT UNSIGNED    NOT NULL DEFAULT 1
                                    COMMENT 'Occurrences of keyword in document',
    relevance_score DECIMAL(8,6)    NOT NULL DEFAULT 0.000000
                                    COMMENT 'TF-IDF or equivalent score (0.0–1.0)',

    CONSTRAINT pk_document_keywords PRIMARY KEY (document_id, keyword_id),
    CONSTRAINT fk_dk_document       FOREIGN KEY (document_id)
        REFERENCES documents (document_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_dk_keyword        FOREIGN KEY (keyword_id)
        REFERENCES keywords (keyword_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Maps documents to extracted keywords with frequency and relevance scores';

-- Reverse-lookup and ranked-search indexes
CREATE INDEX idx_dk_keyword_id ON document_keywords (keyword_id);
CREATE INDEX idx_dk_relevance  ON document_keywords (keyword_id, relevance_score DESC);


-- ============================================================
--  6. document_categories  (M:N junction)
-- ============================================================
CREATE TABLE IF NOT EXISTS document_categories (
    document_id  BIGINT UNSIGNED NOT NULL,
    category_id  INT UNSIGNED    NOT NULL,

    CONSTRAINT pk_document_categories PRIMARY KEY (document_id, category_id),
    CONSTRAINT fk_dc_document         FOREIGN KEY (document_id)
        REFERENCES documents (document_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_dc_category         FOREIGN KEY (category_id)
        REFERENCES categories (category_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Maps documents to categories (many-to-many)';

-- Reverse-lookup: all documents in a category
CREATE INDEX idx_dc_category_id ON document_categories (category_id);


-- ============================================================
--  7. bookmarks
-- ============================================================
CREATE TABLE IF NOT EXISTS bookmarks (
    bookmark_id  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      BIGINT UNSIGNED NOT NULL,
    document_id  BIGINT UNSIGNED NOT NULL,
    note         TEXT                     DEFAULT NULL
                                          COMMENT 'Optional private note by user',
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_bookmarks          PRIMARY KEY (bookmark_id),
    CONSTRAINT uq_bookmarks_user_doc UNIQUE      (user_id, document_id),
    CONSTRAINT fk_bm_user            FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_bm_document        FOREIGN KEY (document_id)
        REFERENCES documents (document_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'User-saved document bookmarks with optional notes';

-- Index
CREATE INDEX idx_bookmarks_user_id ON bookmarks (user_id);


-- ============================================================
--  8. search_history
-- ============================================================
CREATE TABLE IF NOT EXISTS search_history (
    search_id      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        BIGINT UNSIGNED          DEFAULT NULL
                                            COMMENT 'NULL = anonymous / future guest search',
    query_text     VARCHAR(500)    NOT NULL,
    result_count   INT UNSIGNED    NOT NULL DEFAULT 0,
    filters_applied JSON                    DEFAULT NULL
                                            COMMENT 'JSON: {fileType, dateFrom, dateTo, …}',
    ip_address     VARCHAR(45)              DEFAULT NULL
                                            COMMENT 'Supports IPv4 and IPv6',
    search_date    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_search_history PRIMARY KEY (search_id),
    CONSTRAINT fk_sh_user        FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Persisted search query log per user for history and analytics';

-- Indexes
CREATE INDEX idx_sh_user_id    ON search_history (user_id);
CREATE INDEX idx_sh_search_date ON search_history (search_date DESC);

-- Full-text index for popular-query analytics
CREATE FULLTEXT INDEX ft_sh_query_text ON search_history (query_text);


-- ============================================================
--  9. analytics
-- ============================================================
CREATE TABLE IF NOT EXISTS analytics (
    analytics_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      BIGINT UNSIGNED          DEFAULT NULL,
    document_id  BIGINT UNSIGNED          DEFAULT NULL,
    event_type   ENUM(
                     'VIEW',
                     'DOWNLOAD',
                     'SEARCH_CLICK',
                     'UPLOAD',
                     'LOGIN'
                 )               NOT NULL,
    event_date   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address   VARCHAR(45)              DEFAULT NULL,
    session_id   VARCHAR(100)             DEFAULT NULL,
    metadata     JSON                     DEFAULT NULL
                                          COMMENT 'Flexible extra data per event type',

    CONSTRAINT pk_analytics   PRIMARY KEY (analytics_id),
    CONSTRAINT fk_an_user     FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT fk_an_document FOREIGN KEY (document_id)
        REFERENCES documents (document_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'Append-only event log for all user interactions (views, downloads, etc.)';

-- Indexes
CREATE INDEX idx_an_user_id    ON analytics (user_id);
CREATE INDEX idx_an_document_id ON analytics (document_id);
CREATE INDEX idx_an_event_type  ON analytics (event_type);
CREATE INDEX idx_an_event_date  ON analytics (event_date DESC);
CREATE INDEX idx_an_doc_event   ON analytics (document_id, event_type);


-- ============================================================
-- 10. notifications
-- ============================================================
CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL,
    type            ENUM(
                        'INDEXING_COMPLETE',
                        'INDEXING_FAILED',
                        'NEW_DOCUMENT',
                        'SYSTEM'
                    )               NOT NULL,
    title           VARCHAR(255)    NOT NULL,
    message         TEXT            NOT NULL,
    is_read         TINYINT(1)      NOT NULL DEFAULT 0,
    reference_id    BIGINT UNSIGNED          DEFAULT NULL
                                             COMMENT 'ID of related entity (e.g. document_id)',
    reference_type  VARCHAR(50)              DEFAULT NULL
                                             COMMENT 'Type name of related entity (e.g. DOCUMENT)',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at         DATETIME                 DEFAULT NULL,

    CONSTRAINT pk_notifications PRIMARY KEY (notification_id),
    CONSTRAINT fk_notif_user    FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = 'In-app notification inbox generated by backend events';

-- Indexes
CREATE INDEX idx_notif_user_id     ON notifications (user_id);
CREATE INDEX idx_notif_user_unread ON notifications (user_id, is_read);
CREATE INDEX idx_notif_created_at  ON notifications (created_at DESC);

-- ============================================================
--  END OF SCHEMA
-- ============================================================
