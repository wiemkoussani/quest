package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.document.ExtraDocumentInfoDto;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessDocumentDto {

  private String description;
  private Long id;
  private String name;
  private String documentName;
  private String uploader;
  private Date uploadDate;
  private String status;
  private String reasonOfRejection;
  private ExtraDocumentInfoDto extraDocumentInfoDto;
  private List<AfricinvestEntityDto> relatedTo;
  private Set<EdmCategoryDto> categories;
  private Integer year;
  private boolean isObsolete;
  private boolean isUpdatePermited;

  public ProcessDocumentDto() {
  }

  @Deprecated
  public ProcessDocumentDto toDocument() {
    ProcessDocumentDto document = new ProcessDocumentDto();
    if (this.id != null) {
      document.setId(this.id);
    }
    if (this.name != null) {
      document.setName(this.name);
    }
    if (this.description != null) {
      document.setDescription(this.description);
    }
    if (this.year != null) {
      document.setYear(this.year);
    }
    if (this.categories != null) {
      document.setCategories(this.categories);
    }
    if (this.relatedTo != null) {
      document.setRelatedTo(this.relatedTo);
    }
    return document;
  }
}
