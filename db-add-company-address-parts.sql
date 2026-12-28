-- The address of a company in parts. For a database made before this change. Run it once, after a backup.
-- `address` stays the whole address in one line, which every page and the invoice PDF show. Companies that exist
-- already keep theirs as it is, and have no parts until somebody changes their address on the Companies page.

ALTER TABLE `companies`
  MODIFY COLUMN `address` varchar(300) DEFAULT NULL,
  ADD COLUMN `street` varchar(200) DEFAULT NULL AFTER `address`,
  ADD COLUMN `subdistrict` varchar(100) DEFAULT NULL AFTER `street`,
  ADD COLUMN `district` varchar(100) DEFAULT NULL AFTER `subdistrict`,
  ADD COLUMN `province` varchar(100) DEFAULT NULL AFTER `district`,
  ADD COLUMN `postcode` char(5) DEFAULT NULL AFTER `province`;
