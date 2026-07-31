package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportExceptionsTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportHistoryFinalStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportedFolderTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ImportExceptionsHistoryDto {

  private Long id;

  private Date receptionDate;

  private GrantStatusEnum grantStatus;

  private ImportedFolderTypeEnum folderType;

  private ImportExceptionsTypeEnum type;

  private ImportHistoryFinalStatusEnum finalStatus;

  private String details;

  private ImportTypeEnum relatedEntity;

  private String folderName;

  private String benefitDecisionNumber;

  private Integer foundLength;

  private String expectedFormat;
}
