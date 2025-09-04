
CREATE TABLE IF NOT EXISTS product (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  stock_quantity INT NOT NULL,
  unit_price DOUBLE NOT NULL
);

INSERT INTO product(name, stock_quantity, unit_price) VALUES
 ('Laptop', 20, 650.00),
 ('Teclado', 100, 20.00),
 ('Mouse', 120, 12.50)
ON DUPLICATE KEY UPDATE name = VALUES(name);
