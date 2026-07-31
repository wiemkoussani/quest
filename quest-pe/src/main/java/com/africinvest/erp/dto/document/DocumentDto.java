package com.africinvest.erp.dto.document;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class DocumentDto {

  private String description;

  private String summary ;

  private Long id;

  private String name;

  private ExtraDocumentInfoDto extraDocumentInfoDto;

  private boolean exclusive;

  private Date docDate;

  private List<AfricinvestEntityDto> relatedTo;

  private Set<EdmCategoryDto> categories;

  private Integer year;

  private Long dealId;

  private AIUserDto owner;

  private MultipartFile file;

  private Long notifyMe;

  private Date expireDate;

  private List<DocumentDto> versions;

  private Long years;

  private Long months;

  private Long weeks;

  private Long days;

  private String documentName;

  private Date nextSent;

  private Date LastSent;

  private Date uploadDate;

  private String path;

  private GrantStatusEnum ftiGrantStatus;

  private AfricinvestEntityDto africInvestEntityDto;

  private DocumentSourceDto documentSource;

  public DocumentDto() {
    versions = new ArrayList<>();
  }

  public DocumentDto(MultipartFile file, AIUserDto owner) {
    this.file = file;
    this.owner = owner;
  }

  public DocumentDto(String description, Long id, String name) {
    versions = new ArrayList<>();
    this.description = description;
    this.id = id;
    this.name = name;
  }

  @Deprecated
  public Document toDocument() {
    Document document = new Document();
    if (this.id != null) {
      document.setId(this.id);
    }
    if (this.name != null) {
      document.setName(this.name);
    }
    if (this.description != null) {
      document.setDescription(this.description);
    }
    document.setExclusive(this.exclusive);
    if (this.docDate != null) {
      document.setDocDate(this.docDate);
    }
    if (this.year != null) {
      document.setYear(this.year);
    }
    if (this.categories != null) {
      document.setCategories(this.categories.stream().map(EdmCategoryDto::toFundDocumentFolder).collect(Collectors.toSet()));
    }
    if (this.notifyMe != null) {
      document.setNotifyMe(notifyMe);
    }
    if (this.expireDate != null) {
      document.setExpireDate(expireDate);
    }
    if (this.years != null) {
      document.setYears(years);
    }
    if (this.months != null) {
      document.setMonths(months);
    }
    if (this.weeks != null) {
      document.setWeeks(weeks);
    }
    if (this.days != null) {
      document.setDays(days);
    }
    if (this.documentName != null) {
      document.setDocumentName(documentName);
    }

    if (this.versions != null) {
      List<Document> versions = new ArrayList<>();
      for (DocumentDto docDto :
          this.versions
      ) {
        versions.add(docDto.toDocument());
      }
      document.setVersions(versions);
    }

    if (this.path != null) {
      document.setPath(this.path);
    }
    return document;
  }

}
