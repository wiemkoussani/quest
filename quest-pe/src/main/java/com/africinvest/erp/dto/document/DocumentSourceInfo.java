package com.africinvest.erp.dto.document;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentSourceInfo {

  String module;
  String section;
  String originalModule;
  String originalSection;
  List<Long> docIdsRelatedToDynamicSection;
  List<Long> docIdsRelatedToChecklists;

  public DocumentSourceInfo(String module, String section) {
    this.module = module;
    this.section = section;
  }
}
