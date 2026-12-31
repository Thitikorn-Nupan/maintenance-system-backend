-- Signing up with a confirmed email, and logging in with LINE and Google. For a database made before this change.
-- Run it once, after a backup. It only adds two tables.

-- People who signed up and did not open the link in the email yet. They become a user with it
CREATE TABLE `sign_ups` (
  `email` varchar(200) NOT NULL,
  `fullname` varchar(100) NOT NULL,
  `token_hash` char(64) NOT NULL,
  `sent_at` datetime NOT NULL,
  `sent_count` int NOT NULL,
  PRIMARY KEY (`email`),
  UNIQUE KEY `token_hash` (`token_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- The LINE and Google accounts that users log in with. subject is their id there, where small and capital letters differ
CREATE TABLE `users_social` (
  `id` int NOT NULL AUTO_INCREMENT,
  `uid` int NOT NULL,
  `provider` enum('line','google') NOT NULL,
  `subject` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uid` (`uid`,`provider`),
  UNIQUE KEY `subject` (`subject`,`provider`),
  CONSTRAINT `users_social_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
