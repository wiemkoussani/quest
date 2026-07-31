package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.BidirectionalRelationParameterDto;
import java.util.ArrayList;

public class RelationTreeDto {

  private ArrayList<ParameterDto> relationType;

  private ArrayList<ParameterDto> relationRole;

  private ArrayList<BidirectionalRelationParameterDto> bidirectionalRelations;

  public RelationTreeDto() {
    this.relationType = new ArrayList<>();
    this.relationRole = new ArrayList<>();
    this.bidirectionalRelations = new ArrayList<>();
  }

  public ArrayList<ParameterDto> getRelationType() {
    return relationType;
  }

  public void setRelationType(ArrayList<ParameterDto> relationType) {
    this.relationType = relationType;
  }

  public ArrayList<ParameterDto> getRelationRole() {
    return relationRole;
  }

  public void setRelationRole(ArrayList<ParameterDto> relationRole) {
    this.relationRole = relationRole;
  }

  public ArrayList<BidirectionalRelationParameterDto> getBidirectionalRelations() {
    return bidirectionalRelations;
  }

  public void setBidirectionalRelations(
      ArrayList<BidirectionalRelationParameterDto> bidirectionalRelations) {
    this.bidirectionalRelations = bidirectionalRelations;
  }
}
