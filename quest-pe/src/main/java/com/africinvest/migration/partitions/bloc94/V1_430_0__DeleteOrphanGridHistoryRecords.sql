DELETE FGH 
FROM fund_grid_history FGH
LEFT JOIN fund F ON FGH.fund_id = F.id
WHERE F.id IS NULL;

DELETE DPPH
FROM deal_portfolio_performance_history DPPH
LEFT JOIN deal D ON DPPH.deal_id = D.id
WHERE D.id IS NULL;
