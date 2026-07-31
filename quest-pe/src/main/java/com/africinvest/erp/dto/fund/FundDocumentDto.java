package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FundDocumentDto {

  private Long id;

  private String name;

  private String description;

  private Set<EdmCategoryDto> categories;

  private Integer year;

  private AfricinvestEntityDto africInvestEntityDto;

  private List<AfricinvestEntityDto> relatedTo;

  private Date expireDate;

  private Long notifyMe;
  private List<FundDocumentDto> versions;

  private Long years;

  private Long months;

  private Long weeks;

  private Long days;

  private String documentName;

  private Date nextSent;

  private Date LastSent;

  private Date uploadDate;

  public FundDocumentDto() {
    versions = new ArrayList<>();
  }


}
