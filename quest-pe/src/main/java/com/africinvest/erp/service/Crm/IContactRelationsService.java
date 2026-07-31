package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.crm.RelationDto;

import java.util.List;

public interface IContactRelationsService {

  public List<RelationDto> getRelationsByOwner(Long id);

  public RelationDto saveRelation(RelationDto relation, Long owner);

  void deleteRelationContact(Long relationid);


}
