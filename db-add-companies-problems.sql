-- Which types of work each company does. For a database made before this change. Run it once, after a backup.
-- One company has many rows here. The types themselves are shared, because several companies do the same type of work.

CREATE TABLE IF NOT EXISTS `companies_problems` (
    `cid` int NOT NULL,
    `pid` int NOT NULL,
    PRIMARY KEY (`cid`, `pid`),
    KEY `pid` (`pid`),
    CONSTRAINT `companies_problems_ibfk_1` FOREIGN KEY (`cid`) REFERENCES `companies` (`cid`) ON DELETE CASCADE,
    CONSTRAINT `companies_problems_ibfk_2` FOREIGN KEY (`pid`) REFERENCES `problems` (`pid`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- A company does at least the types of work it already has invoices for. An admin adds the others on the Companies page
INSERT INTO `companies_problems` (`cid`, `pid`)
SELECT DISTINCT `cid`, `pid` FROM `invoices_detail` WHERE `cid` IS NOT NULL AND `pid` IS NOT NULL;
