-- Profile photos and email changes for the Account settings page. For a database made before this change.
-- Run it once. It only adds two tables and touches no data.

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
