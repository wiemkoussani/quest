package com.africinvest.erp.domain.workflow;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Setter
@Getter
@Audited
public class TaskFormFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(cascade = CascadeType.PERSIST)
  private TaskFormCompanyFields companyFields = new TaskFormCompanyFields();

  @OneToOne(cascade = CascadeType.PERSIST)
  private TaskFormDealFields dealFields = new TaskFormDealFields();


}
