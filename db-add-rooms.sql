-- The rooms of the dormitory in a table of their own, for the Rooms page. For a database made before this change.
-- Run it once, after a backup. Everybody keeps the room they have.

CREATE TABLE `rooms` (
  `rid` int NOT NULL AUTO_INCREMENT,
  `room_number` varchar(10) NOT NULL,
  PRIMARY KEY (`rid`),
  UNIQUE KEY `room_number` (`room_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Every room that a user has now. Spaces around the number do not make another room, and only spaces are no room
UPDATE `users` SET `room_number` = NULLIF(TRIM(`room_number`), '') WHERE `room_number` IS NOT NULL;

INSERT INTO `rooms` (`room_number`)
SELECT MIN(`room_number`) FROM `users` WHERE `room_number` IS NOT NULL GROUP BY `room_number` ORDER BY MIN(`id`);

-- From now on a user can only have a room from the table. A new number for a room goes along to the users who live there,
-- and a room where somebody lives can not be deleted
ALTER TABLE `users`
  MODIFY COLUMN `room_number` varchar(10) DEFAULT NULL,
  ADD CONSTRAINT `users_ibfk_1` FOREIGN KEY (`room_number`) REFERENCES `rooms` (`room_number`) ON UPDATE CASCADE;
