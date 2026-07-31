package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealProcessService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealProcessServiceImpl implements IDealProcessService {

  private final DealRepository dealRepository;

  @Override
  @Transactional
  public Boolean obligatoryFieldsValidation(Long dealId, DealStatusEnum requestedStatus)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      Company company = deal.getCompany();
      switch (requestedStatus) {
        case SCREENING_COMMITTEE:
          if (company.getSectorsParticipation() == null) {
            return false;
          } else if (company.getEAndgCategory() == null) {
            return false;
          } else if (company.getFinancialsCurrency() == null) {
            return false;
          } else if (company.getAsOfYear() == null) {
            return false;
          } else if (company.getTurnover() == null) {
            return false;
          } else if (deal.getOperationType() == null) {
            return false;
          } else if (deal.getSourcingContext() == null) {
            return false;
          } else if (deal.getFirstInvestment() != null
              && deal.getFirstInvestment().getInvestmentSize() == null) {
            return false;
          } else {
            return true;
          }
        case TERM_SHEET:
          if (deal.getSoughtTransaction() == null) {
            return false;
          } else if (deal.getUseOfFunds() == null) {
            return false;
          } else {
            return true;
          }
        case DUE_DILIGENCE:
          return true;
        case SIGNING:
          if (deal.getIcApprovalDate() == null) {
            return false;
          } else if (deal.getDescriptionApprovedTransaction() == null) {
            return false;
          } else if (deal.getEqLcy() == null) {
            return false;
          } else if (deal.getQuasiEqLcy() == null) {
            return false;
          } else if (deal.getEqFcy() == null) {
            return false;
          } else if (deal.getQuasiEqFcy() == null) {
            return false;
          } else {
            return true;
          }
        case IN_PORTFOLIO:
          if (company.getWebsite() == null) {
            return false;
          } else if (company.getLegalForm() == null) {
            return false;
          } else if (company.getAuditors() == null) {
            return false;
          } else {
            return true;
          }
        default:
          return true;
      }
    } else {
      throw new DealNotFoundException();
    }
  }
}
