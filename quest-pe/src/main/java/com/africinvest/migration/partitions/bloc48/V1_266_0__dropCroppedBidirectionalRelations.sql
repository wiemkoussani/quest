DELETE
FROM BidirectionalRelation
WHERE BidirectionalRelation.relationOwner_id NOT IN (SELECT a.id FROM AfricinvestEntitySummary a);


DELETE
FROM BidirectionalRelation
WHERE BidirectionalRelation.opposite_id NOT IN (SELECT a.id FROM AfricinvestEntitySummary a);
