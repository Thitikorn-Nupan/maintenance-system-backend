-- Merges `members` into `users`, so that one table holds everybody. For a database made before this change. Run it once,
-- after making a backup:  mysqldump -u root maintenance_system_backend > backup.sql
-- Every member becomes a user with a new id, and their invoices follow them (invoices_detail.mid becomes uid).
-- Somebody who had both a login and a member record ends up with two rows, because nothing in the old tables linked them.

-- 1. New columns. This fails before anything has changed if two accounts share an email
ALTER TABLE `users`
    ADD COLUMN `gender` enum('male','female') DEFAULT NULL,
    ADD COLUMN `birthday` date DEFAULT NULL,
    ADD COLUMN `phone` varchar(10) DEFAULT NULL,
    ADD COLUMN `room_number` varchar(4) DEFAULT NULL,
    ADD COLUMN `old_mid` int DEFAULT NULL,
    ADD UNIQUE KEY `email` (`email`),
    ADD UNIQUE KEY `phone` (`phone`);

-- 2. Move the members. They have no email and password yet, an admin adds those on the Users page
INSERT INTO `users` (`fullname`, `gender`, `birthday`, `phone`, `room_number`, `authorities`, `old_mid`)
SELECT `fullname`, `gender`, `birthday`, `m_phone`, `room_number`, 'user', `mid` FROM `members` ORDER BY `mid`;

-- 3. Point the invoices to the new rows
ALTER TABLE `invoices_detail` ADD COLUMN `uid` int DEFAULT NULL AFTER `cid`;
UPDATE `invoices_detail` d JOIN `users` u ON u.`old_mid` = d.`mid` SET d.`uid` = u.`id`;
ALTER TABLE `invoices_detail`
    DROP FOREIGN KEY `invoices_detail_ibfk_2`,
    DROP COLUMN `mid`,
    ADD KEY `uid` (`uid`),
    ADD CONSTRAINT `invoices_detail_ibfk_4` FOREIGN KEY (`uid`) REFERENCES `users` (`id`);

-- 4. The old table is kept under another name. Once everything looks right: DROP TABLE `members_old`;
ALTER TABLE `users` DROP COLUMN `old_mid`;
RENAME TABLE `members` TO `members_old`;
