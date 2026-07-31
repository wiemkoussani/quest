package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
@Getter
@Setter
public class NationalInterestProject extends FtiGrant {

  @ManyToOne
  private Parameter category;

  private String decreeReferences;
}
