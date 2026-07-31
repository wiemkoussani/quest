
SET @dbname = DATABASE();
SET @tablename = "Receivable";
SET @columnname = "calendarEventUID";
SET @columnname2 = "calendarEventSequence";

SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  "SELECT 1",
  CONCAT("ALTER TABLE ", @tablename, " ADD ", @columnname, " varchar(255);")
));
SET @preparedStatement2 = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname2)
  ) > 0,
  "SELECT 1",
  CONCAT("ALTER TABLE ", @tablename, " ADD ", @columnname2, " int(11);")
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

PREPARE alterIfNotExists2 From @preparedStatement2;
EXECUTE alterIfNotExists2;
DEALLOCATE PREPARE alterIfNotExists2;



UPDATE Receivable set calendarEventUID = UUID() where calendarEventUID is null;
UPDATE Receivable set calendarEventSequence = 0;

drop procedure if exists updateAlertNotifs;
CREATE PROCEDURE updateAlertNotifs()
BEGIN
DECLARE CONTINUE HANDLER FOR SQLSTATE '42S02' BEGIN END;
DECLARE CONTINUE HANDLER FOR SQLSTATE '42S21' BEGIN END;
ALTER TABLE ManualAlertNotification ADD COLUMN `genericType` varchar(255);
UPDATE ManualAlertNotification set genericType = 'ALERT';
END ;

drop procedure if exists paramTableExists;
CREATE PROCEDURE paramTableExists()
BEGIN
DECLARE CONTINUE HANDLER FOR SQLSTATE '42S02'
BEGIN
CREATE TABLE `ReceivableEmailParams` (
    `id` bigint(20) NOT NULL,
    `deal_id` bigint(20) DEFAULT NULL,
    `organizer_id` bigint(20) DEFAULT NULL,
    `receivable_id` bigint(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FK_3abkdy27bnvktjcrlkcxnvpsn` (`deal_id`),
    KEY `FK_4mnc2ir467h56gspqow2msbvg` (`organizer_id`),
    KEY `FK_hre4x6ldm6xlcwey2hvnqeyjm` (`receivable_id`),
    CONSTRAINT `FK_3abkdy27bnvktjcrlkcxnvpsn` FOREIGN KEY (`deal_id`) REFERENCES `Deal` (`id`),
    CONSTRAINT `FK_hre4x6ldm6xlcwey2hvnqeyjm` FOREIGN KEY (`receivable_id`) REFERENCES `Receivable` (`id`),
    CONSTRAINT `FK_4mnc2ir467h56gspqow2msbvg` FOREIGN KEY (`organizer_id`) REFERENCES `ai_users` (`id`)
);
END;
SELECT * FROM ReceivableEmailParams;
END ;

drop procedure if exists updateReceivableNotifs;
CREATE PROCEDURE updateReceivableNotifs()
BEGIN
DECLARE done INT DEFAULT FALSE;
DECLARE receivableId Long;
DECLARE receivableFundId Long;
DECLARE receivableCompanyId Long;
DECLARE receivableRepaymentDate Date;
DECLARE dealId Long;
DECLARE maxAlertParamsId Long;
DECLARE maxReceivableParamsId Long;
DECLARE maxEmailEmissionId Long;
DECLARE receivableCursor CURSOR FOR select receivable.id,receivable.fund_id,receivable.company_id,receivable.paymentDate from Receivable as receivable  where TO_DAYS(receivable.paymentDate) - TO_DAYS(NOW()) >= 0;
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
select max(id) into maxAlertParamsId from AlertEmailParams;
IF maxAlertParamsId IS NULL THEN
    set maxAlertParamsId = 0;
END IF;
OPEN receivableCursor;
receivable_loop: LOOP
    FETCH receivableCursor INTO receivableId,receivableFundId,receivableCompanyId,receivableRepaymentDate;
    IF done THEN
      LEAVE receivable_loop;
    END IF;
    BEGIN
        DECLARE CONTINUE HANDLER FOR NOT FOUND BEGIN END;
        select deal.id into dealId from Deal as deal where deal.firstInvestment_id in (select id from InvestmentEntity where investmentEntity_id=receivableFundId) and deal.company_id = receivableCompanyId and deal.investmentType <> 'FOLLOWONINV';
    END;
    IF dealId IS NOT NULL THEN
        insert into ReceivableEmailParams(id,deal_id,receivable_id) values(maxAlertParamsId+1,dealId,receivableId);
        select max(id) into maxReceivableParamsId from ReceivableEmailParams;
        select max(id) into maxEmailEmissionId from EmailEmission;
        insert into EmailEmission(id,creationDate,strategy,scheduledDate,state,params_id) values(maxEmailEmissionId+1,NOW(),'Receivable',receivableRepaymentDate,'Pending',maxReceivableParamsId);
        set maxAlertParamsId = maxAlertParamsId+1;
    END IF;
END LOOP;
CLOSE receivableCursor;
END ;

call updateAlertNotifs();
call paramTableExists();
call updateReceivableNotifs();