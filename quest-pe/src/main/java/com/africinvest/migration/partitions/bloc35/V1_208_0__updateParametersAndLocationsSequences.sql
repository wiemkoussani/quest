update ParameterSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM InvestmentTypeParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM OrderedParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM SynonymParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM ActionPlanCategoryParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM Parameter
        UNION ALL select 0
    )AS subquery)+11
where true;

update LocationSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM Delegation
        UNION ALL
        SELECT MAX(ID) as ID FROM Country
        UNION ALL
        SELECT MAX(ID) as ID FROM Governorate
        UNION ALL
        SELECT MAX(ID) as ID FROM OtherGovernorate
        UNION ALL
        SELECT MAX(ID) as ID FROM Region
        UNION ALL
        SELECT MAX(ID) as ID FROM SubRegion
        UNION ALL
        SELECT MAX(ID) as ID FROM Location
        UNION ALL select 0
    )AS subquery)+11
where true;