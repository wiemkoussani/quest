INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total Capital Gain or Loss on Shares Exited Due', 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Transaction Fee Due Proceeds', 'POSITION.FIELDS.TRANSACTION_FEE_DUE_PROCEEDS', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEE_DUE_PROCEEDS'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Dividends Due Proceeds', 'POSITION.FIELDS.DIVIDENDS_DUE_PROCEEDS', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.DIVIDENDS_DUE_PROCEEDS'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Board Allowance Fee Due', 'POSITION.FIELDS.BOARD_ALLOWANCE_FEE_DUE', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.BOARD_ALLOWANCE_FEE_DUE'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total Revenues Due', 'POSITION.FIELDS.TOTAL_REVENUES_DUE', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_REVENUES_DUE'
);
INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Transaction Fee Due Vs Transaction Fee Perceived', 'POSITION.FIELDS.TRANSACTION_FEE_DUE_VS_TRANSACTION_FEE_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEE_DUE_VS_TRANSACTION_FEE_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Dividends Due Vs Dividends Perceived', 'POSITION.FIELDS.DIVIDENDS_DUE_VS_DIVIDENDS_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.DIVIDENDS_DUE_VS_DIVIDENDS_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Board Allowance Fee Due Vs Board Allowance Fee Perceived', 'POSITION.FIELDS.BOARD_ALLOWANCE_FEE_DUE_VS_BOARD_ALLOWANCE_FEE_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.BOARD_ALLOWANCE_FEE_DUE_VS_BOARD_ALLOWANCE_FEE_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total Revenues Due Vs Total Revenues Perceived', 'POSITION.FIELDS.TOTAL_REVENUES_DUE_VS_TOTAL_REVENUES_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_REVENUES_DUE_VS_TOTAL_REVENUES_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Transaction Fee Perceived', 'POSITION.FIELDS.TRANSACTION_FEE_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TRANSACTION_FEE_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Dividends Perceived', 'POSITION.FIELDS.DIVIDENDS_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.DIVIDENDS_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Board Allowance Fee Perceived', 'POSITION.FIELDS.BOARD_ALLOWANCE_FEE_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.BOARD_ALLOWANCE_FEE_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total Revenues Perceived', 'POSITION.FIELDS.TOTAL_REVENUES_PERCEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_REVENUES_PERCEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total Capital Gain or Loss on Shares Exited Received', 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_RECEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_RECEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total Capital Gain or Loss on Shares Exited Due Vs Total Capital Gain or Loss on Shares Exited Received',
       'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE_VS_RECEIVED', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE_VS_RECEIVED'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total capital gain or loss on shares exited committed transaction method',
       'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_TRANSACTION_METHOD', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_TRANSACTION_METHOD'
);

INSERT INTO position_fields (label, labelKey, visibilityKey)
SELECT 'Total capital gain or loss on shares exited committed weighted cost method',
       'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_WEIGHTED_AVERAGE_COST_METHOD', NULL
    WHERE NOT EXISTS (
    SELECT 1 FROM position_fields WHERE labelKey = 'POSITION.FIELDS.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_WEIGHTED_AVERAGE_COST_METHOD'
);

