package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.dto.company.CompanyDto;
import java.util.List;
import java.util.concurrent.Future;

public interface IDealLifeCycleMailSenderFacadeService {

  public Future<String> sendEmailSubmitMoreInformationRequest(Long miReqId);

  public Future<String> sendEmailAnswerToInformationRequest(Long miReq);

  // @Deprecated
  // public Future<String>
  // sendEmailStatusModificationRequest(StatusModificationRequest request, AIUser
  // validator);

  public Future<String> sendEmailStatusModificationRequest(DynamicStatusModificationRequest request,
      AIUser validator);

  public Future<String> sendEmailValidateRequest(Long valReqId);
  // @Deprecated
  // public Future<String> sendEmailRejectionReason(Long id,DealStatusEnum
  // status,String reasonOfRejection,OtherTeamDto team);

  public Future<String> sendEmailRejectRequest(DynamicValidationRequest valReq);

  // @Deprecated
  // public Future<String> sendEmailDealStatusChanged(Long dealId, DealStatusEnum
  // status);

  public Future<String> sendEmailDealStatusChanged(Long dealId, String status);

  //
  // public Future<String> sendEmailRejectionReason(Long id,DealStatusEnum
  // status,String reasonOfRejection,OtherTeamDto team);

  public void sendEmailCreationDeal(CompanyDto company, String fundName, List<String> emails);

}
