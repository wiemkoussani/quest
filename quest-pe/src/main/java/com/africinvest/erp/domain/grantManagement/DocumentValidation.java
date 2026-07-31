package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.enumerations.grantmanagement.DocumentValidationEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
public class DocumentValidation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private Document document;

  private DocumentValidationEnum validationStatus;
}
