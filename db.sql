CREATE DATABASE IF NOT EXISTS `maintenance_system_backend_modify`;
USE `maintenance_system_backend_modify`;

CREATE TABLE IF NOT EXISTS `companies` (
  `cid` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `address` varchar(200) DEFAULT NULL,
  `c_phone` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  PRIMARY KEY (`cid`),
  UNIQUE KEY `phone` (`c_phone`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `companies` (`cid`, `name`, `address`, `c_phone`) VALUES
	(1, 'TNT Bankok Service', '515/01 Phetkasem Bang Khae Bangkhae Bangkok 10160', '0632323239'),
	(2, 'Sompong Service 24 hours', '181/01 New Road Siphaya Bangkok 10500', '0236523214'),
	(3, 'Boy & M Service', '16/8 Soi Pramaemaree Chan Road Thung Sathorn 10120', '0602323230'),
	(4, 'Buatong Service 24/7 hours', '101/101 Siriphong Road Samranrat Bangkok 10200', '0632221111'),
	(5, 'TNT Bankok Services', '1/103 soi.3 Phetkasem Bang Khae Bangkhae Bangkok 10160', '0939323230'),
	(9, 'JJ Konjaidee Service 24 hours', '4/7 Soi Sukhumvit 23 Klongtoeynua', '0986565656'),
	(13, 'Johny Wood Serivce', '1/565 435 Charoenrat Klong San Khlong San', '0256556656');

CREATE TABLE IF NOT EXISTS `members` (
    `mid` int NOT NULL AUTO_INCREMENT,
    `fullname` varchar(100) DEFAULT NULL,
    `gender` enum('male','female') DEFAULT NULL,
    `birthday` date DEFAULT NULL,
    `m_phone` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
    `room_number` varchar(4) DEFAULT NULL,
    PRIMARY KEY (`mid`),
    UNIQUE KEY `phone` (`m_phone`) USING BTREE
    ) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `members` (`mid`, `fullname`, `gender`, `birthday`, `m_phone`, `room_number`) VALUES
(1, 'somsuk kondee', 'female', '1994-12-14', '0683232171', '6/13'),
(2, 'nong-o jaidee', 'male', '1988-11-26', '0683200137', '7/16'),
(3, 'don rakdee', 'male', '1987-12-01', '0693239399', '6/09'),
(4, 'stree nonburi', 'male', '1995-08-24', '0683200103', '1/09'),
(8, 'maree jaidum', 'female', '1999-12-19', '0632323232', '10/2'),
(9, 'yuwadee banban', 'female', '2000-01-21', '0695623223', '03/7'),
(10, 'saran rankdee', 'male', '1998-12-17', '0656566565', '10/9'),
(12, 'own naja', 'female', '1999-01-19', '0632232323', '12/3');


CREATE TABLE IF NOT EXISTS `problems` (
    `pid` int NOT NULL AUTO_INCREMENT,
    `type` varchar(100) DEFAULT NULL,
    PRIMARY KEY (`pid`),
    UNIQUE KEY `type` (`type`)
    ) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `problems` (`pid`, `type`) VALUES
(3, 'Concrete work'),
(1, 'Electrical work'),
(4, 'Metal work'),
(2, 'Paint work'),
(5, 'Wood work');


CREATE TABLE IF NOT EXISTS `users` (
    `id` int NOT NULL AUTO_INCREMENT,
    `fullname` varchar(100) DEFAULT NULL,
    `email` varchar(200) DEFAULT NULL,
    `password` varchar(255) DEFAULT NULL,
    `authorities` varchar(255) NOT NULL DEFAULT 'user',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `users` (`id`, `fullname`, `email`, `password`, `authorities`) VALUES
(1, 'admin', 'admin@outlook.co.th', '$2a$10$RCFOKAMMiLEzZ79b69WxFO2gKW6Zn4bmoIADeBazijmK8PS4FO5NC', 'admin'),
(2, 'jacky ruder', 'jack@outlook.co.th', '$2a$10$7NLTZ5Vor4d6fN.L3/OZgOwW6BpBILoXnnaIyKu9gtNWJnkwsJb/e', 'user'),
(3, 'alex slider', 'alex@outlook.co.th', '$2a$10$uqPZs0Npj8qF0duYxj4/befipP/zYcIt0avnp2kfwODU92jnJj08.', 'user'),
(4, 'mark ryder', 'mark@outlook.co.th', '$2a$12$U7V7W9AAIDQ1ukKhBo.Ke.wGT2eQEp0JHhbT.6EizCY1E.sqZwGOG', 'user'),
(5, 'ronda roudsii', 'ronda@outlook.co.th', '$2a$10$TBm6LP.IZvBr9eREMdL/feS9ISPnFYo79EiezEFftXX3H8S1YianK', 'user'),
(6, 'keny slider', 'keny@outlook.co.th', '$2a$10$qLaJ.KCEcXQwTCbOU171U.KPiCe52izv4xljjIK49iBxnhiX0fTaS', 'user');


CREATE TABLE IF NOT EXISTS `invoices` (
  `i_id` int NOT NULL AUTO_INCREMENT,
  `date_create` date DEFAULT NULL,
  `iv_id` int DEFAULT NULL,
  PRIMARY KEY (`i_id`) USING BTREE,
  KEY `id_id` (`iv_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `invoices` (`i_id`, `date_create`, `iv_id`) VALUES
	(1, '2024-10-31', 1),
	(3, '2024-02-10', 3),
	(4, '2024-08-01', 4),
	(5, '2024-02-14', 5),
	(6, '2025-01-20', 6),
	(15, '2025-02-23', 15),
	(16, '2024-12-08', 16),
	(20, '2024-12-09', 20),
	(21, '2025-07-02', 21),
	(22, '2025-07-04', 22),
	(23, '2025-07-04', 23),
	(24, '2025-07-04', 24),
	(25, '2025-07-04', 25),
	(26, '2025-07-04', 26),
	(27, '2025-07-04', 27),
	(28, '2025-07-04', 28),
	(29, '2025-07-04', 29),
	(30, '2025-07-04', 30),
	(31, '2025-07-04', 31),
	(32, '2025-07-10', 32),
	(33, '2025-07-27', 33);

CREATE TABLE IF NOT EXISTS `invoices_detail` (
  `iv_id` int NOT NULL AUTO_INCREMENT,
  `cost` decimal(10,0) DEFAULT NULL,
  `description` text,
  `date_start` date DEFAULT NULL,
  `date_end` date DEFAULT NULL,
  `cid` int DEFAULT NULL,
  `mid` int DEFAULT NULL,
  `pid` int DEFAULT NULL,
  PRIMARY KEY (`iv_id`) USING BTREE,
  KEY `cid` (`cid`),
  KEY `mid` (`mid`),
  KEY `pid` (`pid`),
  CONSTRAINT `invoices_detail_ibfk_1` FOREIGN KEY (`cid`) REFERENCES `companies` (`cid`),
  CONSTRAINT `invoices_detail_ibfk_2` FOREIGN KEY (`mid`) REFERENCES `members` (`mid`),
  CONSTRAINT `invoices_detail_ibfk_3` FOREIGN KEY (`pid`) REFERENCES `problems` (`pid`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `invoices_detail` (`iv_id`, `cost`, `description`, `date_start`, `date_end`, `cid`, `mid`, `pid`) VALUES
(1, 12900, 'สีทาบ้าน TOA 90 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2024-10-10', '2024-10-12', 4, 2, 2),
(3, 1200, 'หลอดไฟ LED 1 หลอด\r\nค่าแรงช่าง 300 บาทต่อคน\r\n', '2024-02-10', '2024-05-10', 1, 3, 1),
(4, 1900, 'บานประตูเหล็กงานแท้ 1 บาน\r\nอุปกรณ์เชื่อมบานประตู 1 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2024-07-29', '2024-08-01', 3, 2, 4),
(5, 2000, 'หลอดไฟ LED 3 หลอด\r\nค่าแรงช่าง 300 บาทต่อคน\r\n', '2024-02-13', '2024-02-14', 2, 2, 1),
(6, 19900, 'สีทาบ้าน TOA 130 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 20 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2025-01-15', '2025-01-20', 1, 2, 2),
(15, 21500, 'กระเบื้อง 390 แผ่น\nเครื่องมือสำหรับงานกระเบื้อง 40 ชิ้น\nค่าแรงช่าง 450 บาทต่อคน\n', '2025-03-02', '2025-03-29', 5, 2, 3),
(16, 3500, 'ค่าปูน 1 ถุง \nค่าเช่าเครื่องผสมปูน 1 เครื่อง \nค่าน้ำ 2 แพ็ค\nค่าแรงช่าง 500 ต่อคน', '2024-12-01', '2024-12-08', 2, 4, 3),
(21, 10600, 'สีทาบ้าน TOA 40 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2025-07-02', '2025-07-15', 4, 2, 2),
(22, 13501, 'สีทาบ้าน TOA 40 กระปุก\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\nค่าแรงช่าง 500 บาทต่อคน', '2025-07-04', '2025-07-05', 1, 12, 2),
(25, 4900, 'ค่าปูน 3 ถุง \nค่าเช่าเครื่องผสมปูน 2 เครื่อง \nค่าน้ำ 6 แพ็ค\nค่าแรงช่าง 500 ต่อคน', '2025-07-04', '2025-07-25', 2, 12, 3),
(26, 2500, 'ค่าปูน 210 ถุง ', '2025-07-25', '2025-07-30', 2, 8, 3),
(27, 560, 'ค่าปูน 3 ถุง', '2025-07-04', '2025-07-05', 2, 12, 3),
(28, 301, 'ค่าปูน 3 ถุง', '2025-07-05', '2025-07-12', 4, 10, 3),
(30, 5750, 'หลอดไฟ LED 190 หลอด\nค่าแรงช่าง 300 บาทต่อคน', '2025-07-12', '2025-09-18', 4, 12, 1),
(31, 7500, 'ประตู 1 บาน\nเก้าอี้ 19 ตัว\nค่าแรง 500 ต่อคน', '2025-06-04', '2025-06-25', 13, 8, 5),
(32, 9501, 'สีทาบ้าน TOA 1990 กระปุก\nอุปกรณ์ ทาสีบ้าน 1900 ชิ้น \nค่าแรงช่าง 300 บาทต่อคน', '2025-07-11', '2025-07-28', 9, 1, 2),
(33, 691, 'ปูกระเบื้อง 10 แผ่น\nค่าแรงช่าง 350', '2025-07-27', '2025-07-28', 3, 10, 3);
