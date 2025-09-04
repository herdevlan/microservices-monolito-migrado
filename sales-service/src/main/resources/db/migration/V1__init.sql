
CREATE TABLE IF NOT EXISTS orders (
  id BIGSERIAL PRIMARY KEY,
  sale_number VARCHAR(40) UNIQUE NOT NULL,
  product_id INT,
  quantity INT,
  unit_price NUMERIC(15,2),
  total_amount NUMERIC(15,2),
  customer_name VARCHAR(150),
  sale_date DATE,
  status VARCHAR(20),
  created_at TIMESTAMP DEFAULT now()
);
