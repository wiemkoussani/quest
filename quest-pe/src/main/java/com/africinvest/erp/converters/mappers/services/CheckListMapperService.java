package com.africinvest.erp.converters.mappers.services;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.AllArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CheckListMapperService {

  private SessionBean sessionBean;

  @Named("getAlterable")
  public boolean getAlterable(AIUser applicant) {
    AIUser currentUser = sessionBean.getUser();
    if (currentUser != null) {
      return currentUser.equals(applicant);
    }
    return false;
  }
}
