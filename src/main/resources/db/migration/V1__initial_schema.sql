-- Enable PGVector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    plan VARCHAR(20) NOT NULL DEFAULT 'FREE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_users_email ON users(email);

-- Log files table
CREATE TABLE log_files (
    id BIGSERIAL PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    content TEXT,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_log_files_user_id ON log_files(user_id);

-- Analysis jobs table
CREATE TABLE analysis_jobs (
    id BIGSERIAL PRIMARY KEY,
    job_id VARCHAR(255) UNIQUE NOT NULL,
    log_file_id BIGINT NOT NULL REFERENCES log_files(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    result TEXT,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP
);

CREATE INDEX idx_analysis_jobs_job_id ON analysis_jobs(job_id);
CREATE INDEX idx_analysis_jobs_user_id ON analysis_jobs(user_id);

-- Chunk embeddings table
CREATE TABLE chunk_embeddings (
    id BIGSERIAL PRIMARY KEY,
    log_file_id BIGINT NOT NULL REFERENCES log_files(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    chunk_index INTEGER NOT NULL,
    chunk_text TEXT,
    embedding vector(1536),
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_chunk_embeddings_log_file_id ON chunk_embeddings(log_file_id);
CREATE INDEX idx_chunk_embeddings_user_id ON chunk_embeddings(user_id);
CREATE INDEX idx_chunk_embeddings_embedding ON chunk_embeddings USING ivfflat (embedding vector_cosine_ops);

-- Usage records table
CREATE TABLE usage_records (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    bytes_used BIGINT NOT NULL,
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL,
    UNIQUE(user_id, year, month)
);

CREATE INDEX idx_usage_records_user_id ON usage_records(user_id);
CREATE INDEX idx_usage_records_user_year_month ON usage_records(user_id, year, month);

