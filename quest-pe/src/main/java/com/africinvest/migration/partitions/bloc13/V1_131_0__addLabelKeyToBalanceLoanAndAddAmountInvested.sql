INSERT INTO CashflowFields (label, lastModification, labelKey, visibilityKey)
VALUES ('Amount invested/received by SPV', NOW(), 'CASHFLOW_DIALOG.AMOUNT_INVESTED_BY_SPV',
        'fundCashflows.amountInvestedInSPV');

UPDATE CashflowFields
SET labelKey = 'CASHFLOW_DIALOG.BALANCE_LOAN'
WHERE label = 'Balance Loan';

