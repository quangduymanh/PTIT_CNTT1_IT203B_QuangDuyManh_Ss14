create database Flash_Sale;
use Flash_Sale;
CREATE TABLE Users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE Products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    price DOUBLE NOT NULL,
    stock INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE Orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DOUBLE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
);
CREATE TABLE Order_Details (
    detail_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT,
    product_id INT,
    quantity INT,
    price DOUBLE,
    FOREIGN KEY (order_id) REFERENCES Orders(order_id),
    FOREIGN KEY (product_id) REFERENCES Products(product_id)
);
DELIMITER $$

CREATE PROCEDURE SP_GetTopBuyers(IN top_n INT)
BEGIN
    SELECT
        u.user_id,
        u.username,
        SUM(o.total) AS total_spent
    FROM Users u
    JOIN Orders o ON u.user_id = o.user_id
    GROUP BY u.user_id, u.username
    ORDER BY total_spent DESC
    LIMIT top_n;
END $$

DELIMITER ;

CALL SP_GetTopBuyers(5);


DELIMITER $$

CREATE FUNCTION FUNC_CalculateProductRevenue(p_id INT)
RETURNS DOUBLE
DETERMINISTIC
BEGIN
    DECLARE total DOUBLE;

    SELECT SUM(quantity * price)
    INTO total
    FROM Order_Details
    WHERE product_id = p_id;

    RETURN IFNULL(total, 0);
END $$

DELIMITER ;

SELECT FUNC_CalculateProductRevenue(1);
select * from products;