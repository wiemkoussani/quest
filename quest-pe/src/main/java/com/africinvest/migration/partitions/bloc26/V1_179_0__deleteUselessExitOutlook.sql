DELETE e1
FROM ExitOutlook e1
JOIN ExitOutlook e2
  ON e1.deal_id = e2.deal_id
  AND e1.id < e2.id;
