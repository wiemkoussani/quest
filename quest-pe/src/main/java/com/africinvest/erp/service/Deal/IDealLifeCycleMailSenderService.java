package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.dto.company.CompanyDto;

import java.util.List;

public interface IDealLifeCycleMailSenderService {


  public void sendEmailSubmitMoreInformationRequest(Long miReqId);

  public void sendEmailAnswerToInformationRequest(Long miReqId);

  public void sendEmailStatusModificationRequest(DynamicStatusModificationRequest request,
                                                 AIUser validator);

  public void sendEmailValidateRequest(Long valReqId);

  public void sendEmailRejectRequest(DynamicValidationRequest valReq);

  public void sendEmailStatusChanged(Long dealId, String targetStatus);

  public void sendEmailCreationDeal(CompanyDto company, String fundName, List<String> emails);

}
