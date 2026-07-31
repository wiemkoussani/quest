package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
public class DealLifeCycleMailSenderFacadeServiceImpl implements
    IDealLifeCycleMailSenderFacadeService {

  @Lazy
  private final IDealLifeCycleMailSenderService mailSender;

  @Override
  @Async
  public Future<String> sendEmailAnswerToInformationRequest(Long miReqId) {
    mailSender.sendEmailAnswerToInformationRequest(miReqId);
    return null;
  }

  @Override
  @Async
  public Future<String> sendEmailRejectRequest(DynamicValidationRequest valReq) {
    mailSender.sendEmailRejectRequest(valReq);
    return null;
  }

  @Override
  @Async
  public Future<String> sendEmailStatusModificationRequest(DynamicStatusModificationRequest request,
                                                           AIUser validator) {
    mailSender.sendEmailStatusModificationRequest(request, validator);
    return null;
  }

  @Override
  @Async
  public Future<String> sendEmailSubmitMoreInformationRequest(Long miReqId) {
    mailSender.sendEmailSubmitMoreInformationRequest(miReqId);
    return null;
  }

  @Override
  @Async
  public Future<String> sendEmailValidateRequest(Long valReqId) {
    mailSender.sendEmailValidateRequest(valReqId);
    return null;
  }

  @Override
  @Async
  public Future<String> sendEmailDealStatusChanged(Long dealId, String status) {
    mailSender.sendEmailStatusChanged(dealId, status);
    return null;
  }

  @Override
  public void sendEmailCreationDeal(CompanyDto company, String fundName, List<String> emails) {
    mailSender.sendEmailCreationDeal(company, fundName, emails);
  }
}
