INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Soft Amount Committed', 'POSITION.FIELDS.SOFT_AMOUNT_COMMITTED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.SOFT_AMOUNT_COMMITTED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Hard Amount Committed', 'POSITION.FIELDS.HARD_AMOUNT_COMMITTED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.HARD_AMOUNT_COMMITTED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Soft Committed Uncalled', 'POSITION.FIELDS.SOFT_COMMITTED_UNCALLED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.SOFT_COMMITTED_UNCALLED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Hard Committed Uncalled', 'POSITION.FIELDS.HARD_COMMITTED_UNCALLED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.HARD_COMMITTED_UNCALLED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Amount Disbursed', 'POSITION.FIELDS.AMOUNT_DISBURSED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.AMOUNT_DISBURSED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Amount Called', 'POSITION.FIELDS.AMOUNT_CALLED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.AMOUNT_CALLED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Amount Called Not Disbursed', 'POSITION.FIELDS.AMOUNT_CALLED_NOT_DISBURSED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.AMOUNT_CALLED_NOT_DISBURSED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Quantity Disbursed', 'POSITION.FIELDS.QUANTITY_DISBURSED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.QUANTITY_DISBURSED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Hard Committed Not Disbursed', 'POSITION.FIELDS.HARD_COMMITTED_NOT_DISBURSED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.HARD_COMMITTED_NOT_DISBURSED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Acquired Quantity', 'POSITION.FIELDS.TOTAL_ACQUIRED_QUANTITY', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_ACQUIRED_QUANTITY'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Nominal Acquired', 'POSITION.FIELDS.NOMINAL_ACQUIRED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.NOMINAL_ACQUIRED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Acquisition Fees', 'POSITION.FIELDS.TOTAL_ACQUISITION_FEES', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_ACQUISITION_FEES'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Amount Paid', 'POSITION.FIELDS.TOTAL_AMOUNT_PAID', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_AMOUNT_PAID'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Quantity Sold', 'POSITION.FIELDS.TOTAL_QUANTITY_SOLD', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_QUANTITY_SOLD'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Amount Sold', 'POSITION.FIELDS.TOTAL_AMOUNT_SOLD', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_AMOUNT_SOLD'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Transfer Costs', 'POSITION.FIELDS.TOTAL_TRANSFER_COSTS', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_TRANSFER_COSTS'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Amount Ceded', 'POSITION.FIELDS.TOTAL_AMOUNT_CEDED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_AMOUNT_CEDED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Remaining Quantity', 'POSITION.FIELDS.TOTAL_REMAINING_QUANTITY', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_REMAINING_QUANTITY'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Remaining Quantity T1', 'POSITION.FIELDS.REMAINING_QUANTITY_T1', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.REMAINING_QUANTITY_T1'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Remaining Quantity T2', 'POSITION.FIELDS.REMAINING_QUANTITY_T2', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.REMAINING_QUANTITY_T2'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Remaining Quantity T3', 'POSITION.FIELDS.REMAINING_QUANTITY_T3', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.REMAINING_QUANTITY_T3'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Nominal Amount Ceded', 'POSITION.FIELDS.NOMINAL_AMOUNT_CEDED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.NOMINAL_AMOUNT_CEDED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Nominal Remaining', 'POSITION.FIELDS.TOTAL_NOMINAL_REMAINING', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_NOMINAL_REMAINING'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Transaction Fee Due', 'POSITION.FIELDS.TRANSACTION_FEE_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEE_DUE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Dividends Due', 'POSITION.FIELDS.DIVIDENDS_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.DIVIDENDS_DUE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Attendance Tokens Due', 'POSITION.FIELDS.ATTENDANCE_TOKENS_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.ATTENDANCE_TOKENS_DUE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Sale PV Due', 'POSITION.FIELDS.SALE_PV_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.SALE_PV_DUE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Transaction Fee Received', 'POSITION.FIELDS.TRANSACTION_FEE_RECEIVED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEE_RECEIVED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Dividends Received', 'POSITION.FIELDS.DIVIDENDS_RECEIVED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.DIVIDENDS_RECEIVED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Attendance Tokens Received', 'POSITION.FIELDS.ATTENDANCE_TOKENS_RECEIVED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.ATTENDANCE_TOKENS_RECEIVED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Sale PV Received', 'POSITION.FIELDS.SALE_PV_RECEIVED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.SALE_PV_RECEIVED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Revenues Realized', 'POSITION.FIELDS.TOTAL_REVENUES_REALIZED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_REVENUES_REALIZED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Transaction Fee Receivable', 'POSITION.FIELDS.TRANSACTION_FEE_RECEIVABLE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEE_RECEIVABLE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Dividends Receivable', 'POSITION.FIELDS.DIVIDENDS_RECEIVABLE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.DIVIDENDS_RECEIVABLE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Attendance Tokens Receivable', 'POSITION.FIELDS.ATTENDANCE_TOKENS_RECEIVABLE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.ATTENDANCE_TOKENS_RECEIVABLE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Sale PV Receivable', 'POSITION.FIELDS.SALE_PV_RECEIVABLE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.SALE_PV_RECEIVABLE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Revenues Receivable', 'POSITION.FIELDS.TOTAL_REVENUES_RECEIVABLE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_REVENUES_RECEIVABLE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Principal Invoiced', 'POSITION.FIELDS.PRINCIPAL_INVOICED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.PRINCIPAL_INVOICED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Principal Paid', 'POSITION.FIELDS.PRINCIPAL_PAID', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.PRINCIPAL_PAID'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Principal Due', 'POSITION.FIELDS.PRINCIPAL_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.PRINCIPAL_DUE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Net Interests Invoiced', 'POSITION.FIELDS.NET_INTERESTS_INVOICED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.NET_INTERESTS_INVOICED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Net Interests Paid', 'POSITION.FIELDS.NET_INTERESTS_PAID', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.NET_INTERESTS_PAID'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Net Interests Due', 'POSITION.FIELDS.NET_INTERESTS_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.NET_INTERESTS_DUE'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Transaction Fees Invoiced', 'POSITION.FIELDS.TRANSACTION_FEES_INVOICED', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEES_INVOICED'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Transaction Fees Paid', 'POSITION.FIELDS.TRANSACTION_FEES_PAID', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEES_PAID'
);


INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Transaction Fees Due', 'POSITION.FIELDS.TRANSACTION_FEES_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEES_DUE'
);

INSERT INTO PositionFields (label, labelKey, visibilityKey)
SELECT 'Total Amount Due', 'POSITION.FIELDS.TOTAL_AMOUNT_DUE', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM PositionFields WHERE labelKey = 'POSITION.FIELDS.TOTAL_AMOUNT_DUE'
);