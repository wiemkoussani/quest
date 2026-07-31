package com.africinvest.erp.dto.mailing;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class MailTemplateDto {

  private Long id;

  private String name;

  private String jsonData;

  private String htmlData;

  private Long creationDate;

  private Boolean isGallery = false;

  private MailingTemplateRelatedToEnum relatedTo;

  private MailTemplateRelatedEventEnum relatedEvent;

  private List<MailingMergeTags> mergeTags = new ArrayList<>();

  private String imageUrl;


  public MailTemplateDto(String name, String jsonData, String htmlData) {
    this.name = name;
    this.jsonData = jsonData;
    this.htmlData = htmlData;
  }

  public MailTemplateDto(String name, String jsonData, Boolean isGallery) {
    this.name = name;
    this.jsonData = jsonData;
    this.isGallery = isGallery;
  }

}
