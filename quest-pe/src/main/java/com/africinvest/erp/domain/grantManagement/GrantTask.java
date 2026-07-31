package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.grantmanagement.GrantTeamRoleEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class GrantTask extends Task {

  @ManyToOne
  private AIUser concernedUser;
  @OneToMany
  private List<DocumentValidation> documentValidation = new ArrayList<>();
  private GrantTeamRoleEnum role;
  private Boolean validation;
  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

}
