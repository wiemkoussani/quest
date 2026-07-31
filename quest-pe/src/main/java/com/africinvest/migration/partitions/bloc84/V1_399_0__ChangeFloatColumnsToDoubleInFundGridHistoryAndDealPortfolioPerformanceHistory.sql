ALTER TABLE `FundGridHistory`
    CHANGE COLUMN `dpi` `dpi` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `grossMoic` `grossMoic` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `rvpi` `rvpi` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `tvpi` `tvpi` DOUBLE NULL DEFAULT NULL ;


ALTER TABLE `DealPortfolioPerformanceHistory`
    CHANGE COLUMN `costMultiple` `costMultiple` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `divested` `divested` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `held` `held` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `overallCostMultiple` `overallCostMultiple` DOUBLE NULL DEFAULT NULL ,
    CHANGE COLUMN `unrealizedCostMultiple` `unrealizedCostMultiple` DOUBLE NULL DEFAULT NULL ;
