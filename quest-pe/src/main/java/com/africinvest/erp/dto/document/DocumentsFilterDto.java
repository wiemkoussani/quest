package com.africinvest.erp.dto.document;

import com.africinvest.erp.enumerations.DocumentLinkedToEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentsFilterDto {

  List<DocumentLinkedToEnum> linkedToEnums;
  private List<Long> funds;
  private List<Long> categories;
  private List<Integer> years;
  private List<Long> relatedToList;
  private List<Long> entityIds;
  private List<Long> lastVersionsIds;
  private List<Long> documentSources;

  public DocumentsFilterDto() {
    linkedToEnums = new ArrayList<>();
    funds = new ArrayList<Long>();
    categories = new ArrayList<Long>();
    years = new ArrayList<Integer>();
    relatedToList = new ArrayList<Long>();
    entityIds = new ArrayList<Long>();
    lastVersionsIds = new ArrayList<Long>();
    documentSources = new ArrayList<>();
  }

}
