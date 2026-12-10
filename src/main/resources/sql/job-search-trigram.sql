-- Chạy riêng trên PostgreSQL bằng tài khoản có quyền cài extension và tạo index.
-- Dùng psql ở chế độ autocommit để CREATE INDEX CONCURRENTLY chạy ngoài giao dịch.
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_jobs_title_trgm
    ON jobs USING GIN (LOWER(title) gin_trgm_ops);
