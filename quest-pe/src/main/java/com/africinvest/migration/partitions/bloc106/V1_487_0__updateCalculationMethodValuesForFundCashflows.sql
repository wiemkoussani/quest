UPDATE fund_cashflow
SET calculationMethod = 'AVERAGE_ACQUISITION_METHOD'
WHERE calculationMethod = 'WEIGHTED_AVERAGE_COST_METHOD';

UPDATE fund_cashflow
SET calculationMethod = 'SHARE_PRICE_ACQUISITION_PRICE_METHOD'
WHERE calculationMethod = 'TRANSACTION_BASED_METHOD';
