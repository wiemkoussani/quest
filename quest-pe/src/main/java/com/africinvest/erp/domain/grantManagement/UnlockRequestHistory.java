package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UnlockRequestHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private UnlockRequestStatusEnum status;

  private Date launchDate;

  private Date validationOrRejectionDate;

  private GrantStatusEnum requestedStatus;

  @OneToMany
  private List<GrantProcessStep> steps = new ArrayList<>();
  @OneToOne
  private Document grantOrderDocument;
}
