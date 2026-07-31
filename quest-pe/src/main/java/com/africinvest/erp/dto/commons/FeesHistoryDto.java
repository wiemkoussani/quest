package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeesHistoryDto {

  private Date date;

  private String description;

  private Long id;

  private Double invoicedInLcy;

  private AIUserDto invoiceUploadedBy;

  private Double paidInLcy;

  private Double paidInFcy;

  private List<DocumentDto> documents;
}
