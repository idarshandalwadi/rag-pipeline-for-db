INSERT INTO customers (name, email, city)
VALUES
('Rahul Sharma', 'rahul@example.com', 'Mumbai'),
('Priya Patel', 'priya@example.com', 'Ahmedabad'),
('Amit Shah', 'amit@example.com', 'Pune'),
('Neha Mehta', 'neha@example.com', 'Delhi'),
('Rohan Verma', 'rohan@example.com', 'Bangalore');

INSERT INTO products
(name, category, description, price, stock_quantity)
VALUES
(
    'MacBook Air M3',
    'Laptop',
    'Apple MacBook Air powered by the M3 chip. It features a lightweight design, long battery life and a high resolution Retina display. Suitable for developers, students and business users.',
    99999.00,
    15
),
(
    'Dell XPS 14',
    'Laptop',
    'Premium Dell laptop with Intel processor, high resolution display and modern lightweight design. Suitable for software development, productivity and professional workloads.',
    124999.00,
    8
),
(
    'Lenovo ThinkPad E14',
    'Laptop',
    'Business focused laptop with a durable design, comfortable keyboard and reliable performance. Suitable for office work and software development.',
    69999.00,
    25
),
(
    'iPhone 16',
    'Mobile',
    'Apple smartphone with advanced camera capabilities, powerful processor, high quality display and long battery life.',
    79999.00,
    20
),
(
    'Samsung Galaxy S25',
    'Mobile',
    'Premium Samsung smartphone featuring a high resolution display, advanced camera system and powerful processor.',
    74999.00,
    18
),
(
    'Sony WH-1000XM5',
    'Headphones',
    'Premium wireless headphones with active noise cancellation, high quality audio and long battery life.',
    29999.00,
    12
),
(
    'Logitech MX Master 3S',
    'Accessories',
    'Wireless productivity mouse designed for developers and professionals with customizable buttons and precise tracking.',
    8999.00,
    30
),
(
    'Keychron K2',
    'Accessories',
    'Compact mechanical wireless keyboard suitable for developers and professionals. Supports multiple devices and provides a comfortable typing experience.',
    7499.00,
    5
);

INSERT INTO orders
(customer_id, order_date, status, total_amount)
VALUES
(1, '2026-08-10 10:30:00', 'DELIVERED', 99999.00),
(2, '2026-08-12 14:15:00', 'SHIPPED', 29999.00),
(3, '2026-08-15 11:45:00', 'CONFIRMED', 79999.00),
(4, '2026-08-18 16:20:00', 'DELIVERED', 78998.00),
(5, '2026-08-20 09:10:00', 'PENDING', 124999.00);

INSERT INTO order_items
(order_id, product_id, quantity, unit_price)
VALUES
(1, 1, 1, 99999.00),
(2, 6, 1, 29999.00),
(3, 4, 1, 79999.00),
(4, 7, 1, 8999.00),
(4, 8, 2, 7499.00),
(5, 2, 1, 124999.00);
