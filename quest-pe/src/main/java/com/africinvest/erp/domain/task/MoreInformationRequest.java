package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MoreInformationRequest {

  @ManyToOne
  private AIUser applicant;

  @Column
  private String answer;

  @Column
  private boolean currentMoreInformationRequest = true;

  @ManyToOne
  private AIUser concerned;

  @Column
  private Date date;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private String requestText;

  @ManyToOne
  private ValidationRequest validationRequest;

  @Column
  private Boolean archived;
}
