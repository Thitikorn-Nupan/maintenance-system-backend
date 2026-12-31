CREATE DATABASE IF NOT EXISTS `maintenance_system_backend_modify`;
USE `maintenance_system_backend_modify`;

CREATE TABLE IF NOT EXISTS `companies` (
  `cid` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `address` varchar(300) DEFAULT NULL,
  `street` varchar(200) DEFAULT NULL,
  `subdistrict` varchar(100) DEFAULT NULL,
  `district` varchar(100) DEFAULT NULL,
  `province` varchar(100) DEFAULT NULL,
  `postcode` char(5) DEFAULT NULL,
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


-- The types of work each company does
CREATE TABLE IF NOT EXISTS `companies_problems` (
    `cid` int NOT NULL,
    `pid` int NOT NULL,
    PRIMARY KEY (`cid`, `pid`),
    KEY `pid` (`pid`),
    CONSTRAINT `companies_problems_ibfk_1` FOREIGN KEY (`cid`) REFERENCES `companies` (`cid`) ON DELETE CASCADE,
    CONSTRAINT `companies_problems_ibfk_2` FOREIGN KEY (`pid`) REFERENCES `problems` (`pid`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `companies_problems` (`cid`, `pid`) VALUES
(1, 1),
(1, 2),
(2, 1),
(2, 3),
(3, 3),
(3, 4),
(4, 1),
(4, 2),
(4, 3),
(5, 3),
(9, 2),
(13, 5);

CREATE TABLE IF NOT EXISTS `rooms` (
    `rid` int NOT NULL AUTO_INCREMENT,
    `room_number` varchar(10) NOT NULL,
    PRIMARY KEY (`rid`),
    UNIQUE KEY `room_number` (`room_number`)
    ) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `rooms` (`rid`, `room_number`) VALUES
(1, '6/13'),
(2, '7/16'),
(3, '6/09'),
(4, '1/09'),
(5, '10/2'),
(6, '03/7'),
(7, '10/9'),
(8, '12/3');

-- Everybody: admins, residents with a login, and residents without one (no email and password)
CREATE TABLE IF NOT EXISTS `users` (
    `id` int NOT NULL AUTO_INCREMENT,
    `fullname` varchar(100) DEFAULT NULL,
    `email` varchar(200) DEFAULT NULL,
    `password` varchar(255) DEFAULT NULL,
    `authorities` varchar(255) NOT NULL DEFAULT 'user',
    `gender` enum('male','female') DEFAULT NULL,
    `birthday` date DEFAULT NULL,
    `phone` varchar(10) DEFAULT NULL,
    `room_number` varchar(10) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `email` (`email`),
    UNIQUE KEY `phone` (`phone`),
    KEY `room_number` (`room_number`),
    CONSTRAINT `users_ibfk_1` FOREIGN KEY (`room_number`) REFERENCES `rooms` (`room_number`) ON UPDATE CASCADE
    ) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `users` (`id`, `fullname`, `email`, `password`, `authorities`, `gender`, `birthday`, `phone`, `room_number`) VALUES
(1, 'admin', 'admin@outlook.co.th', '$2a$10$RCFOKAMMiLEzZ79b69WxFO2gKW6Zn4bmoIADeBazijmK8PS4FO5NC', 'admin', NULL, NULL, NULL, NULL),
(2, 'jacky ruder', 'jack@outlook.co.th', '$2a$10$7NLTZ5Vor4d6fN.L3/OZgOwW6BpBILoXnnaIyKu9gtNWJnkwsJb/e', 'user', NULL, NULL, NULL, NULL),
(3, 'alex slider', 'alex@outlook.co.th', '$2a$10$uqPZs0Npj8qF0duYxj4/befipP/zYcIt0avnp2kfwODU92jnJj08.', 'user', NULL, NULL, NULL, NULL),
(4, 'mark ryder', 'mark@outlook.co.th', '$2a$12$U7V7W9AAIDQ1ukKhBo.Ke.wGT2eQEp0JHhbT.6EizCY1E.sqZwGOG', 'user', NULL, NULL, NULL, NULL),
(5, 'ronda roudsii', 'ronda@outlook.co.th', '$2a$10$TBm6LP.IZvBr9eREMdL/feS9ISPnFYo79EiezEFftXX3H8S1YianK', 'user', NULL, NULL, NULL, NULL),
(6, 'keny slider', 'keny@outlook.co.th', '$2a$10$qLaJ.KCEcXQwTCbOU171U.KPiCe52izv4xljjIK49iBxnhiX0fTaS', 'user', NULL, NULL, NULL, NULL),
(7, 'somsuk kondee', NULL, NULL, 'user', 'female', '1994-12-14', '0683232171', '6/13'),
(8, 'nong-o jaidee', NULL, NULL, 'user', 'male', '1988-11-26', '0683200137', '7/16'),
(9, 'don rakdee', NULL, NULL, 'user', 'male', '1987-12-01', '0693239399', '6/09'),
(10, 'stree nonburi', NULL, NULL, 'user', 'male', '1995-08-24', '0683200103', '1/09'),
(11, 'maree jaidum', NULL, NULL, 'user', 'female', '1999-12-19', '0632323232', '10/2'),
(12, 'yuwadee banban', NULL, NULL, 'user', 'female', '2000-01-21', '0695623223', '03/7'),
(13, 'saran rankdee', NULL, NULL, 'user', 'male', '1998-12-17', '0656566565', '10/9'),
(14, 'own naja', NULL, NULL, 'user', 'female', '1999-01-19', '0632232323', '12/3');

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
  `uid` int DEFAULT NULL,
  `pid` int DEFAULT NULL,
  PRIMARY KEY (`iv_id`) USING BTREE,
  KEY `cid` (`cid`),
  KEY `uid` (`uid`),
  KEY `pid` (`pid`),
  CONSTRAINT `invoices_detail_ibfk_1` FOREIGN KEY (`cid`) REFERENCES `companies` (`cid`),
  CONSTRAINT `invoices_detail_ibfk_3` FOREIGN KEY (`pid`) REFERENCES `problems` (`pid`),
  CONSTRAINT `invoices_detail_ibfk_4` FOREIGN KEY (`uid`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `invoices_detail` (`iv_id`, `cost`, `description`, `date_start`, `date_end`, `cid`, `uid`, `pid`) VALUES
(1, 12900, 'สีทาบ้าน TOA 90 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2024-10-10', '2024-10-12', 4, 8, 2),
(3, 1200, 'หลอดไฟ LED 1 หลอด\r\nค่าแรงช่าง 300 บาทต่อคน\r\n', '2024-02-10', '2024-05-10', 1, 9, 1),
(4, 1900, 'บานประตูเหล็กงานแท้ 1 บาน\r\nอุปกรณ์เชื่อมบานประตู 1 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2024-07-29', '2024-08-01', 3, 8, 4),
(5, 2000, 'หลอดไฟ LED 3 หลอด\r\nค่าแรงช่าง 300 บาทต่อคน\r\n', '2024-02-13', '2024-02-14', 2, 8, 1),
(6, 19900, 'สีทาบ้าน TOA 130 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 20 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2025-01-15', '2025-01-20', 1, 8, 2),
(15, 21500, 'กระเบื้อง 390 แผ่น\nเครื่องมือสำหรับงานกระเบื้อง 40 ชิ้น\nค่าแรงช่าง 450 บาทต่อคน\n', '2025-03-02', '2025-03-29', 5, 8, 3),
(16, 3500, 'ค่าปูน 1 ถุง \nค่าเช่าเครื่องผสมปูน 1 เครื่อง \nค่าน้ำ 2 แพ็ค\nค่าแรงช่าง 500 ต่อคน', '2024-12-01', '2024-12-08', 2, 10, 3),
(21, 10600, 'สีทาบ้าน TOA 40 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n', '2025-07-02', '2025-07-15', 4, 8, 2),
(22, 13501, 'สีทาบ้าน TOA 40 กระปุก\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\nค่าแรงช่าง 500 บาทต่อคน', '2025-07-04', '2025-07-05', 1, 14, 2),
(25, 4900, 'ค่าปูน 3 ถุง \nค่าเช่าเครื่องผสมปูน 2 เครื่อง \nค่าน้ำ 6 แพ็ค\nค่าแรงช่าง 500 ต่อคน', '2025-07-04', '2025-07-25', 2, 14, 3),
(26, 2500, 'ค่าปูน 210 ถุง ', '2025-07-25', '2025-07-30', 2, 11, 3),
(27, 560, 'ค่าปูน 3 ถุง', '2025-07-04', '2025-07-05', 2, 14, 3),
(28, 301, 'ค่าปูน 3 ถุง', '2025-07-05', '2025-07-12', 4, 13, 3),
(30, 5750, 'หลอดไฟ LED 190 หลอด\nค่าแรงช่าง 300 บาทต่อคน', '2025-07-12', '2025-09-18', 4, 14, 1),
(31, 7500, 'ประตู 1 บาน\nเก้าอี้ 19 ตัว\nค่าแรง 500 ต่อคน', '2025-06-04', '2025-06-25', 13, 11, 5),
(32, 9501, 'สีทาบ้าน TOA 1990 กระปุก\nอุปกรณ์ ทาสีบ้าน 1900 ชิ้น \nค่าแรงช่าง 300 บาทต่อคน', '2025-07-11', '2025-07-28', 9, 7, 2),
(33, 691, 'ปูกระเบื้อง 10 แผ่น\nค่าแรงช่าง 350', '2025-07-27', '2025-07-28', 3, 13, 3);

CREATE TABLE IF NOT EXISTS `users_photos` (
  `uid` int NOT NULL,
  `photo` mediumblob NOT NULL,
  PRIMARY KEY (`uid`),
  CONSTRAINT `users_photos_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- The last email change of a user: waiting until they open the link that was sent there, or done since confirmed_at
CREATE TABLE IF NOT EXISTS `email_changes` (
  `uid` int NOT NULL,
  `email` varchar(200) NOT NULL,
  `token_hash` char(64) NOT NULL,
  `sent_at` datetime NOT NULL,
  `confirmed_at` datetime DEFAULT NULL,
  PRIMARY KEY (`uid`),
  UNIQUE KEY `token_hash` (`token_hash`),
  CONSTRAINT `email_changes_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- People who signed up and did not open the link in the email yet. They become a user with it
CREATE TABLE IF NOT EXISTS `sign_ups` (
  `email` varchar(200) NOT NULL,
  `fullname` varchar(100) NOT NULL,
  `token_hash` char(64) NOT NULL,
  `sent_at` datetime NOT NULL,
  `sent_count` int NOT NULL,
  PRIMARY KEY (`email`),
  UNIQUE KEY `token_hash` (`token_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- The LINE and Google accounts that users log in with. subject is their id there, where small and capital letters differ
CREATE TABLE IF NOT EXISTS `users_social` (
  `id` int NOT NULL AUTO_INCREMENT,
  `uid` int NOT NULL,
  `provider` enum('line','google') NOT NULL,
  `subject` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uid` (`uid`,`provider`),
  UNIQUE KEY `subject` (`subject`,`provider`),
  CONSTRAINT `users_social_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
