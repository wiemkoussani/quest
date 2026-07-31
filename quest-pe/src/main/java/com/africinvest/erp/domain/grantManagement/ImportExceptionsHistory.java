package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportExceptionsTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportHistoryFinalStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportedFolderTypeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ImportExceptionsHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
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


  public ImportExceptionsHistory(Date receptionDate, GrantStatusEnum grantStatus, ImportedFolderTypeEnum folderType, ImportExceptionsTypeEnum type, ImportHistoryFinalStatusEnum finalStatus, String details, ImportTypeEnum relatedEntity, String folderName, String benefitDecisionNumber, Integer foundLength, String expectedFormat) {
    this.receptionDate = receptionDate;
    this.grantStatus = grantStatus;
    this.folderType = folderType;
    this.type = type;
    this.finalStatus = finalStatus;
    this.details = details;
    this.relatedEntity = relatedEntity;
    this.folderName = folderName;
    this.benefitDecisionNumber = benefitDecisionNumber;
    this.foundLength = foundLength;
    this.expectedFormat = expectedFormat;
  }
}
