-- Sample seed data (auto-loaded by Spring Boot on startup against H2)
INSERT INTO products (name, description, price, stock_quantity, category, created_at, updated_at) VALUES
('Wireless Mouse', 'Ergonomic wireless mouse with USB receiver', 19.99, 150, 'Electronics', NOW(), NOW()),
('Mechanical Keyboard', 'RGB backlit mechanical keyboard', 79.99, 80, 'Electronics', NOW(), NOW()),
('Office Chair', 'Ergonomic mesh office chair', 149.99, 40, 'Furniture', NOW(), NOW()),
('Notebook Set', 'Pack of 3 ruled notebooks', 9.99, 300, 'Stationery', NOW(), NOW());
