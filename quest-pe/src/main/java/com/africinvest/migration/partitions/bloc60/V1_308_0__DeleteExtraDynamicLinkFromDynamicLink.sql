-- Delete rows where the corresponding Company record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN Company co ON dl.company_id = co.id
WHERE dl.company_id IS NOT NULL
  AND co.id IS NULL;

-- Delete rows where the corresponding Contact record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN Contact c ON dl.contact_id = c.id
WHERE dl.contact_id IS NOT NULL
  AND c.id IS NULL;

-- Delete rows where the corresponding Deal record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN Deal d ON dl.deal_id = d.id
WHERE dl.deal_id IS NOT NULL
  AND d.id IS NULL;

-- Delete rows where the corresponding EntitySummary record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN AfricinvestEntitySummary es ON dl.entitySummary_id = es.id
WHERE dl.entitySummary_id IS NOT NULL
  AND es.id IS NULL;

-- Delete rows where the corresponding Fund record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN Fund f ON dl.fund_id = f.id
WHERE dl.fund_id IS NOT NULL
  AND f.id IS NULL;

-- Delete rows where the corresponding Investor record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN Investor i ON dl.investor_id = i.id
WHERE dl.investor_id IS NOT NULL
  AND i.id IS NULL;

-- Delete rows where the corresponding FundRaising record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN FundRaising fr ON dl.fundRaising_id = fr.id
WHERE dl.fundRaising_id IS NOT NULL
  AND fr.id IS NULL;

-- Delete rows where the corresponding User record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN ai_users u ON dl.user_id = u.id
WHERE dl.user_id IS NOT NULL
  AND u.id IS NULL;

-- Delete rows where the corresponding FundContacts record is missing
DELETE dl
FROM DynamicLink dl
LEFT JOIN FundContacts fc ON dl.fundContacts_id = fc.id
WHERE dl.fundContacts_id IS NOT NULL
  AND fc.id IS NULL;
