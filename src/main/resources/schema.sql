-- ==============================================================================
-- DATABASE SCHEMA & MIGRATION: AUTH & USER MANAGEMENT (JobHub)
-- Nhóm A – Authentication & Authorization
-- PostgreSQL Dialect
-- ==============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ==============================================================================
-- 0. TỰ ĐỘNG XỬ LÝ NÂNG CẤP TỪ BẢNG CŨ (NẾU CÓ)
-- ==============================================================================
ALTER TABLE IF EXISTS users ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE IF EXISTS users ADD COLUMN IF NOT EXISTS email_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE IF EXISTS users ALTER COLUMN status TYPE VARCHAR(30);

ALTER TABLE IF EXISTS roles ALTER COLUMN is_system DROP NOT NULL;
ALTER TABLE IF EXISTS roles ALTER COLUMN is_system SET DEFAULT TRUE;

-- Xóa bảng refresh_tokens cũ nếu còn cấu trúc cũ để tự động tạo lại chuẩn hóa với token_hash và revoked_at
DROP TABLE IF EXISTS refresh_tokens CASCADE;

-- ==============================================================================
-- 1. BẢNG users
-- ==============================================================================
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20),
    avatar_url TEXT,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_login_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);

-- ==============================================================================
-- 2. BẢNG roles
-- ==============================================================================
CREATE TABLE IF NOT EXISTS roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    is_system BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==============================================================================
-- 3. BẢNG user_roles: QUAN HỆ User - Role (PK kết hợp user_id, role_id)
-- ==============================================================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role_id ON user_roles(role_id);

-- ==============================================================================
-- 4. BẢNG refresh_tokens: QUẢN LÝ REFRESH TOKEN
-- ==============================================================================
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_token_hash ON refresh_tokens(token_hash);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_id ON refresh_tokens(user_id);

-- ==============================================================================
-- 5. BẢNG email_verifications: XÁC MINH EMAIL (NẾU CÓ DÙNG)
-- ==============================================================================
CREATE TABLE IF NOT EXISTS email_verifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_email_verifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_email_verifications_token ON email_verifications(token);
ALTER TABLE email_verifications ADD COLUMN IF NOT EXISTS failed_attempts INTEGER NOT NULL DEFAULT 0;
CREATE INDEX IF NOT EXISTS idx_email_verifications_user_created ON email_verifications(user_id, created_at DESC);

-- ==============================================================================
-- 6. BẢNG password_reset_tokens: ĐẶT LẠI MẬT KHẨU (NẾU CÓ DÙNG)
-- ==============================================================================
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_password_reset_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_password_reset_tokens_token ON password_reset_tokens(token);

-- ==============================================================================
-- KHỞI TẠO CÁC ROLE HỆ THỐNG
-- ==============================================================================
INSERT INTO roles (id, name, description, is_system, created_at)
VALUES 
    (gen_random_uuid(), 'ROLE_CANDIDATE', 'Vai trò ứng viên tìm việc', TRUE, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'ROLE_RECRUITER', 'Vai trò nhà tuyển dụng', TRUE, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'ROLE_ADMIN', 'Vai trò quản trị viên hệ thống', TRUE, CURRENT_TIMESTAMP)
ON CONFLICT (name) DO NOTHING;


-- ==============================================================================
-- NHÓM B – CANDIDATE PROFILE (HỒ SƠ ỨNG VIÊN)
-- ==============================================================================

-- 1. BẢNG candidate_profiles: THÔNG TIN HỒ SƠ ỨNG VIÊN (QUAN HỆ 1:1 VỚI USERS)
CREATE TABLE IF NOT EXISTS candidate_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    headline VARCHAR(255),
    date_of_birth DATE,
    gender VARCHAR(20),
    address TEXT,
    province_code VARCHAR(20),
    summary TEXT,
    years_of_experience NUMERIC(4, 1) DEFAULT 0,
    expected_salary_min NUMERIC(15, 2),
    expected_salary_max NUMERIC(15, 2),
    preferred_job_title VARCHAR(255),
    employment_status VARCHAR(30) NOT NULL DEFAULT 'OPEN_TO_WORK',
    is_searchable BOOLEAN NOT NULL DEFAULT FALSE,
    profile_visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_candidate_employment_status CHECK (employment_status IN ('OPEN_TO_WORK', 'NOT_LOOKING')),
    CONSTRAINT chk_candidate_profile_visibility CHECK (profile_visibility IN ('PUBLIC', 'RECRUITERS_ONLY', 'PRIVATE')),
    CONSTRAINT chk_candidate_salary_range CHECK (expected_salary_max IS NULL OR expected_salary_min IS NULL OR expected_salary_max >= expected_salary_min)
);

ALTER TABLE candidate_profiles
    DROP CONSTRAINT IF EXISTS chk_candidate_profile_visibility,
    ADD CONSTRAINT chk_candidate_profile_visibility CHECK (profile_visibility IN ('PUBLIC', 'RECRUITERS_ONLY', 'PRIVATE'));

CREATE INDEX IF NOT EXISTS idx_candidate_profiles_user_id ON candidate_profiles(user_id);
CREATE INDEX IF NOT EXISTS idx_candidate_profiles_search ON candidate_profiles(is_searchable, profile_visibility, employment_status);
CREATE INDEX IF NOT EXISTS idx_candidate_profiles_province ON candidate_profiles(province_code);

-- 2. BẢNG candidate_educations: HỌC VẤN CỦA ỨNG VIÊN
CREATE TABLE IF NOT EXISTS candidate_educations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    school_name VARCHAR(255) NOT NULL,
    degree VARCHAR(100),
    major VARCHAR(150),
    start_date DATE NOT NULL,
    end_date DATE,
    description TEXT,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_educations_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_education_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE INDEX IF NOT EXISTS idx_candidate_educations_candidate_id ON candidate_educations(candidate_id);

-- 3. BẢNG candidate_experiences: KINH NGHIỆM LÀM VIỆC
CREATE TABLE IF NOT EXISTS candidate_experiences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    job_title VARCHAR(150) NOT NULL,
    employment_type VARCHAR(50),
    start_date DATE NOT NULL,
    end_date DATE,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_experiences_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_experience_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE INDEX IF NOT EXISTS idx_candidate_experiences_candidate_id ON candidate_experiences(candidate_id);

-- 4. BẢNG candidate_projects: DỰ ÁN CỦA ỨNG VIÊN
CREATE TABLE IF NOT EXISTS candidate_projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    role VARCHAR(150),
    technologies TEXT,
    project_url VARCHAR(500),
    github_url VARCHAR(500),
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_projects_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_project_dates CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date)
);

CREATE INDEX IF NOT EXISTS idx_candidate_projects_candidate_id ON candidate_projects(candidate_id);

-- 5. BẢNG candidate_certifications: CHỨNG CHỈ CỦA ỨNG VIÊN
CREATE TABLE IF NOT EXISTS candidate_certifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    issuer VARCHAR(255) NOT NULL,
    issued_at DATE NOT NULL,
    expires_at DATE,
    credential_url VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_certifications_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_certification_dates CHECK (expires_at IS NULL OR expires_at >= issued_at)
);

CREATE INDEX IF NOT EXISTS idx_candidate_certifications_candidate_id ON candidate_certifications(candidate_id);

-- 6. BẢNG skills: DANH MỤC KỸ NĂNG CHUẨN
CREATE TABLE IF NOT EXISTS skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_skills_slug ON skills(slug);
CREATE INDEX IF NOT EXISTS idx_skills_category ON skills(category);

-- 7. BẢNG candidate_skills: KỸ NĂNG CỦA ỨNG VIÊN (PK KẾT HỢP candidate_id, skill_id)
CREATE TABLE IF NOT EXISTS candidate_skills (
    candidate_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    proficiency_level VARCHAR(30),
    years_of_experience NUMERIC(4, 1) DEFAULT 0,
    PRIMARY KEY (candidate_id, skill_id),
    CONSTRAINT fk_candidate_skills_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_candidate_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_candidate_skills_candidate_id ON candidate_skills(candidate_id);
CREATE INDEX IF NOT EXISTS idx_candidate_skills_skill_id ON candidate_skills(skill_id);

-- 8. BẢNG companies (BẢNG ĐẠI DIỆN CHO FK CỦA candidate_hidden_companies TRƯỚC KHI TẠO NHÓM C)
CREATE TABLE IF NOT EXISTS companies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    logo_url VARCHAR(500),
    description TEXT,
    website VARCHAR(500),
    address VARCHAR(500),
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE companies
    ADD COLUMN IF NOT EXISTS logo_url VARCHAR(500),
    ADD COLUMN IF NOT EXISTS description TEXT,
    ADD COLUMN IF NOT EXISTS website VARCHAR(500),
    ADD COLUMN IF NOT EXISTS address VARCHAR(500),
    ADD COLUMN IF NOT EXISTS verified BOOLEAN NOT NULL DEFAULT FALSE;

-- 9. BẢNG candidate_hidden_companies: CÔNG TY BỊ ỨNG VIÊN CHẶN (PK KẾT HỢP candidate_id, company_id)
CREATE TABLE IF NOT EXISTS candidate_hidden_companies (
    candidate_id UUID NOT NULL,
    company_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (candidate_id, company_id),
    CONSTRAINT fk_hidden_companies_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_hidden_companies_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_hidden_companies_candidate_id ON candidate_hidden_companies(candidate_id);
CREATE INDEX IF NOT EXISTS idx_hidden_companies_company_id ON candidate_hidden_companies(company_id);


-- ==============================================================================
-- NHÓM C – QUẢN LÝ CV (CANDIDATE CVS)
-- ==============================================================================

-- 1. BẢNG candidate_cvs: QUẢN LÝ CV ỨNG VIÊN (UPLOADED & ONLINE)
CREATE TABLE IF NOT EXISTS candidate_cvs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    target_position VARCHAR(255),
    cv_type VARCHAR(20) NOT NULL,
    file_key TEXT,
    original_file_name VARCHAR(255),
    mime_type VARCHAR(100),
    file_size BIGINT,
    template_id UUID,
    content_json JSONB,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    is_searchable BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_cvs_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_candidate_cvs_type CHECK (cv_type IN ('UPLOADED', 'ONLINE'))
);

ALTER TABLE candidate_cvs ADD COLUMN IF NOT EXISTS target_position VARCHAR(255);

-- Index tra cứu danh sách CV của ứng viên
CREATE INDEX IF NOT EXISTS idx_candidate_cvs_candidate_id ON candidate_cvs(candidate_id);

-- Index phục vụ tìm kiếm CV cho phép NTD tìm kiếm
CREATE INDEX IF NOT EXISTS idx_candidate_cvs_searchable ON candidate_cvs(candidate_id, is_searchable);

-- PARTIAL UNIQUE INDEX: Mỗi Candidate chỉ có tối đa một CV mặc định (is_default = TRUE)
CREATE UNIQUE INDEX IF NOT EXISTS idx_candidate_cvs_unique_default 
ON candidate_cvs (candidate_id) 
WHERE is_default = TRUE;

-- ==============================================================================
-- NHÓM D – TIN TUYỂN DỤNG VÀ VIỆC LÀM ĐÃ LƯU
-- ==============================================================================

CREATE TABLE IF NOT EXISTS industries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    industry_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT,
    benefits TEXT,
    province_code VARCHAR(20),
    address VARCHAR(500),
    salary_min NUMERIC(15, 2),
    salary_max NUMERIC(15, 2),
    salary_negotiable BOOLEAN NOT NULL DEFAULT FALSE,
    required_experience_years NUMERIC(4, 1) NOT NULL DEFAULT 0,
    employment_type VARCHAR(30) NOT NULL,
    work_mode VARCHAR(30) NOT NULL,
    job_level VARCHAR(30) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMPTZ,
    deadline TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id) REFERENCES companies (id),
    CONSTRAINT fk_jobs_industry FOREIGN KEY (industry_id) REFERENCES industries (id),
    CONSTRAINT chk_jobs_status CHECK (
        status IN ('DRAFT', 'PENDING_APPROVAL', 'PUBLISHED', 'PAUSED', 'REJECTED', 'CLOSED', 'EXPIRED')
    ),
    CONSTRAINT chk_jobs_employment_type CHECK (
        employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'FREELANCE', 'INTERNSHIP')
    ),
    CONSTRAINT chk_jobs_work_mode CHECK (work_mode IN ('ONSITE', 'REMOTE', 'HYBRID')),
    CONSTRAINT chk_jobs_level CHECK (
        job_level IN ('INTERN', 'FRESHER', 'JUNIOR', 'MIDDLE', 'SENIOR',
                      'TEAM_LEAD', 'MANAGER', 'DIRECTOR', 'EXECUTIVE')
    ),
    CONSTRAINT chk_jobs_salary CHECK (
        (salary_min IS NULL OR salary_min >= 0)
        AND (salary_max IS NULL OR salary_max >= 0)
        AND (salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max)
    ),
    CONSTRAINT chk_jobs_experience CHECK (required_experience_years >= 0),
    CONSTRAINT chk_jobs_quantity CHECK (quantity > 0)
);

CREATE INDEX IF NOT EXISTS idx_jobs_company_id ON jobs(company_id);
CREATE INDEX IF NOT EXISTS idx_jobs_industry_id ON jobs(industry_id);
CREATE INDEX IF NOT EXISTS idx_jobs_province_code ON jobs(province_code);
CREATE INDEX IF NOT EXISTS idx_jobs_status_published_at ON jobs(status, published_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_jobs_status_deadline ON jobs(status, deadline);

CREATE TABLE IF NOT EXISTS saved_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    job_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_saved_jobs_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_jobs_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT uq_saved_jobs_user_job UNIQUE (user_id, job_id)
);

CREATE INDEX IF NOT EXISTS idx_saved_jobs_user_created_at ON saved_jobs(user_id, created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_saved_jobs_job_id ON saved_jobs(job_id);

-- ==============================================================================
-- NHÓM E – HỒ SƠ ỨNG TUYỂN
-- ==============================================================================

CREATE TABLE IF NOT EXISTS company_recruiters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    recruiter_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_company_recruiters_company_recruiter UNIQUE (company_id, recruiter_id)
);

CREATE INDEX IF NOT EXISTS idx_company_recruiters_recruiter ON company_recruiters(recruiter_id, company_id);

CREATE TABLE IF NOT EXISTS job_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id UUID NOT NULL REFERENCES jobs(id),
    company_id UUID NOT NULL REFERENCES companies(id),
    applicant_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_title VARCHAR(255) NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    applicant_name VARCHAR(150) NOT NULL,
    cover_letter TEXT,
    source_cv_id UUID NOT NULL,
    cv_type VARCHAR(20) NOT NULL CHECK (cv_type IN ('ONLINE', 'UPLOADED')),
    cv_title VARCHAR(255) NOT NULL,
    cv_target_position VARCHAR(255),
    cv_template_id UUID,
    cv_file_name VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'APPLIED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_job_applications_applicant_job UNIQUE (applicant_id, job_id),
    CONSTRAINT chk_job_application_status CHECK (
        status IN ('APPLIED', 'REVIEWING', 'SHORTLISTED', 'INTERVIEW', 'OFFERED', 'HIRED', 'REJECTED', 'WITHDRAWN')
    )
);

CREATE INDEX IF NOT EXISTS idx_job_applications_applicant_created ON job_applications(applicant_id, created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_job_applications_company_created ON job_applications(company_id, created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_job_applications_job ON job_applications(job_id);

CREATE TABLE IF NOT EXISTS job_application_cv_snapshots (
    application_id UUID PRIMARY KEY REFERENCES job_applications(id) ON DELETE CASCADE,
    content_json JSONB,
    pdf_content BYTEA,
    CONSTRAINT chk_job_application_snapshot_content CHECK ((content_json IS NULL) <> (pdf_content IS NULL))
);

CREATE TABLE IF NOT EXISTS job_application_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES job_applications(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMPTZ,
    CONSTRAINT job_application_events_status_check CHECK (
        status IN ('APPLIED', 'REVIEWING', 'SHORTLISTED', 'INTERVIEW', 'OFFERED', 'HIRED', 'REJECTED', 'WITHDRAWN')
    )
);

CREATE INDEX IF NOT EXISTS idx_job_application_events_application_created ON job_application_events(application_id, created_at, id);

-- Giữ nguyên lịch sử và thông báo của hồ sơ đã tạo bằng quy trình cũ.
-- ACCEPTED trước đây chỉ xác nhận hồ sơ phù hợp.
DO 'BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conrelid IN (''job_applications''::regclass, ''job_application_events''::regclass)
          AND contype = ''c''
          AND pg_get_constraintdef(oid) LIKE ''%SUBMITTED%''
    ) THEN
        ALTER TABLE job_applications
            DROP CONSTRAINT IF EXISTS chk_job_application_status,
            DROP CONSTRAINT IF EXISTS job_applications_status_check;
        ALTER TABLE job_application_events DROP CONSTRAINT IF EXISTS job_application_events_status_check;

        UPDATE job_applications
        SET status = CASE status
            WHEN ''SUBMITTED'' THEN ''APPLIED''
            WHEN ''UNDER_REVIEW'' THEN ''REVIEWING''
            WHEN ''ACCEPTED'' THEN ''SHORTLISTED''
        END
        WHERE status IN (''SUBMITTED'', ''UNDER_REVIEW'', ''ACCEPTED'');

        UPDATE job_application_events
        SET status = CASE status
            WHEN ''SUBMITTED'' THEN ''APPLIED''
            WHEN ''UNDER_REVIEW'' THEN ''REVIEWING''
            WHEN ''ACCEPTED'' THEN ''SHORTLISTED''
        END
        WHERE status IN (''SUBMITTED'', ''UNDER_REVIEW'', ''ACCEPTED'');

        ALTER TABLE job_applications
            ALTER COLUMN status SET DEFAULT ''APPLIED'',
            ADD CONSTRAINT chk_job_application_status CHECK (
                status IN (''APPLIED'', ''REVIEWING'', ''SHORTLISTED'', ''INTERVIEW'',
                           ''OFFERED'', ''HIRED'', ''REJECTED'', ''WITHDRAWN'')
            );
        ALTER TABLE job_application_events
            ADD CONSTRAINT job_application_events_status_check CHECK (
                status IN (''APPLIED'', ''REVIEWING'', ''SHORTLISTED'', ''INTERVIEW'',
                           ''OFFERED'', ''HIRED'', ''REJECTED'', ''WITHDRAWN'')
            );
    END IF;
END;';

-- NHÓM F – XÉT DUYỆT DOANH NGHIỆP VÀ QUYỀN ĐĂNG TIN
ALTER TABLE companies ADD COLUMN IF NOT EXISTS tax_code VARCHAR(32);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS contact_email VARCHAR(255);
CREATE UNIQUE INDEX IF NOT EXISTS uq_companies_tax_code ON companies(tax_code);

ALTER TABLE company_recruiters ADD COLUMN IF NOT EXISTS can_publish_jobs BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS company_review_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    recruiter_id UUID NOT NULL REFERENCES users(id),
    request_type VARCHAR(20) NOT NULL CHECK (request_type IN ('VERIFY_COMPANY','JOIN_COMPANY')),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED')),
    note TEXT,
    document_filename VARCHAR(255) NOT NULL,
    review_note TEXT,
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_company_review_pending
    ON company_review_requests(company_id, recruiter_id) WHERE status = 'PENDING';
CREATE INDEX IF NOT EXISTS idx_company_review_recruiter ON company_review_requests(recruiter_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_company_review_status ON company_review_requests(status, created_at DESC);

CREATE TABLE IF NOT EXISTS company_review_documents (
    request_id UUID PRIMARY KEY REFERENCES company_review_requests(id) ON DELETE CASCADE,
    pdf_content BYTEA NOT NULL
);

-- NHÓM G – HỒ SƠ DOANH NGHIỆP, CHI NHÁNH VÀ NHÂN SỰ
ALTER TABLE companies ADD COLUMN IF NOT EXISTS cover_url VARCHAR(500);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS industry_id UUID REFERENCES industries(id);

-- Chỉ khởi tạo quyền từ hồ sơ xác minh cũ khi bổ sung cột lần đầu.
DO 'BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_attribute WHERE attrelid = ''company_recruiters''::regclass
            AND attname = ''can_manage_company'' AND NOT attisdropped
    ) THEN
        ALTER TABLE company_recruiters ADD COLUMN can_manage_company BOOLEAN NOT NULL DEFAULT FALSE;
        UPDATE company_recruiters m
        SET can_manage_company = TRUE
        WHERE EXISTS (
            SELECT 1 FROM company_review_requests r
            JOIN companies c ON c.id = r.company_id
            JOIN users u ON u.id = r.recruiter_id
            WHERE r.company_id = m.company_id AND r.recruiter_id = m.recruiter_id
                AND r.request_type = ''VERIFY_COMPANY'' AND r.status = ''APPROVED''
                AND c.verified AND u.email_verified AND u.status = ''ACTIVE''
        );
    END IF;
END;';

CREATE TABLE IF NOT EXISTS company_branches (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL,
    province_code VARCHAR(20)
);

CREATE INDEX IF NOT EXISTS idx_company_branches_company_name ON company_branches(company_id, name, id);

CREATE TABLE IF NOT EXISTS company_invitations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    invited_by UUID NOT NULL REFERENCES users(id),
    can_publish_jobs BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'REVOKED', 'EXPIRED')),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_company_invitations_pending
    ON company_invitations(company_id, email) WHERE status = 'PENDING';
CREATE INDEX IF NOT EXISTS idx_company_invitations_email_created ON company_invitations(email, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_company_invitations_company_created ON company_invitations(company_id, created_at DESC);

-- NHÓM H – KIỂM DUYỆT TIN TUYỂN DỤNG VÀ THỐNG KÊ LƯỢT XEM
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS application_email VARCHAR(255);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS application_instructions TEXT;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS submitted_at TIMESTAMPTZ;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS reviewed_at TIMESTAMPTZ;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS reviewed_by UUID REFERENCES users(id);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS review_note TEXT;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

DO 'BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conrelid = ''jobs''::regclass AND contype = ''c''
          AND strpos(pg_get_constraintdef(oid), chr(39) || ''PENDING'' || chr(39)) > 0
    ) THEN
        ALTER TABLE jobs
            DROP CONSTRAINT IF EXISTS chk_jobs_status,
            DROP CONSTRAINT IF EXISTS jobs_status_check;
        UPDATE jobs SET status = ''PENDING_APPROVAL'', submitted_at = updated_at WHERE status = ''PENDING'';
        ALTER TABLE jobs ADD CONSTRAINT chk_jobs_status CHECK (
            status IN (''DRAFT'', ''PENDING_APPROVAL'', ''PUBLISHED'', ''PAUSED'', ''REJECTED'', ''CLOSED'', ''EXPIRED'')
        );
    END IF;
END;';

CREATE INDEX IF NOT EXISTS idx_jobs_company_updated ON jobs(company_id, updated_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_jobs_status_updated ON jobs(status, updated_at DESC, id DESC);

CREATE TABLE IF NOT EXISTS job_view_counters (
    job_id UUID PRIMARY KEY REFERENCES jobs(id) ON DELETE CASCADE,
    view_count BIGINT NOT NULL DEFAULT 0 CHECK (view_count >= 0)
);
