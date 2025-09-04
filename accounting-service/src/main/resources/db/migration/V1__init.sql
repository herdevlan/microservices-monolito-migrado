
CREATE TABLE IF NOT EXISTS journal (
  id BIGSERIAL PRIMARY KEY,
  journal_entry_number VARCHAR(40) UNIQUE NOT NULL,
  entry_date DATE,
  account_code VARCHAR(50),
  description VARCHAR(255),
  debit NUMERIC(15,2),
  credit NUMERIC(15,2),
  source_document VARCHAR(100),
  created_by VARCHAR(100),
  created_at TIMESTAMP DEFAULT now()
);
