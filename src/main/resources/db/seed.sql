-- ============================================================
--  UDAY SearchX — Seed Data
--  Run AFTER schema.sql
--  Purpose: Default admin, sample users, root categories
-- ============================================================

USE udaysearchx;

-- ============================================================
--  users
--  password_hash values are BCrypt hashes of:
--    admin123  → $2a$12$...
--    user123   → $2a$12$...
--  Replace with real BCrypt-generated hashes in production.
-- ============================================================
INSERT INTO users (username, email, password_hash, role, is_active)
VALUES
    ('admin',
     'admin@udaysearchx.com',
     '$2a$12$RIxMaVST3.vVsGw5Udb3XeVDw4PLhV9RGIPHjM6SfhFqK7zNLYMGy',
     'ADMIN',
     1),

    ('uday',
     'uday@udaysearchx.com',
     '$2a$12$K7UvXvFt.8G.h4qoYf1JFO9VRqy7VLa2UZhMTN8.oJQIVj7r3bB2K',
     'USER',
     1),

    ('testuser',
     'testuser@udaysearchx.com',
     '$2a$12$K7UvXvFt.8G.h4qoYf1JFO9VRqy7VLa2UZhMTN8.oJQIVj7r3bB2K',
     'USER',
     1);


-- ============================================================
--  categories
--  Root categories first (parent_category_id = NULL),
--  then child categories referencing parent IDs.
-- ============================================================

-- Root categories
INSERT INTO categories (name, description, parent_category_id)
VALUES
    ('Technology',  'Technology, software, and hardware documents',   NULL),
    ('Finance',     'Financial reports, invoices, and statements',    NULL),
    ('Legal',       'Contracts, agreements, and legal documents',     NULL),
    ('Education',   'Research papers, lecture notes, and textbooks',  NULL),
    ('HR',          'Human resources, policies, and onboarding docs', NULL),
    ('Operations',  'SOPs, manuals, and operational guidelines',      NULL),
    ('Marketing',   'Marketing plans, brochures, and campaign docs',  NULL),
    ('General',     'Uncategorised or miscellaneous documents',       NULL);

-- Child categories under Technology (parent = 1)
INSERT INTO categories (name, description, parent_category_id)
VALUES
    ('Software Development', 'Code docs, API references, design docs', 1),
    ('Data Science',         'ML models, datasets, analysis reports',  1),
    ('Networking',           'Network diagrams, configs, protocols',    1),
    ('Cybersecurity',        'Security audits, policies, pen-test docs',1);

-- Child categories under Finance (parent = 2)
INSERT INTO categories (name, description, parent_category_id)
VALUES
    ('Invoices',      'Vendor and customer invoices',         2),
    ('Annual Reports','Yearly financial statements',          2),
    ('Tax Documents', 'GST, income tax, and compliance docs', 2);

-- Child categories under Education (parent = 4)
INSERT INTO categories (name, description, parent_category_id)
VALUES
    ('Research Papers', 'Academic and industry research',   4),
    ('Lecture Notes',   'Class notes and study materials',  4),
    ('Certifications',  'Course certificates and badges',   4);


-- ============================================================
--  keywords  (sample seed — real keywords inserted by IndexingService)
-- ============================================================
INSERT INTO keywords (keyword_text)
VALUES
    ('java'),
    ('servlet'),
    ('mysql'),
    ('search'),
    ('document'),
    ('upload'),
    ('authentication'),
    ('database'),
    ('report'),
    ('pdf');


-- ============================================================
--  END OF SEED DATA
-- ============================================================
