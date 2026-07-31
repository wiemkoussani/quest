package com.africinvest.erp.service.impl.dealAndCompanyOpportunity;

import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.converters.mappers.InvestmentEntityMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.DealOpportunityRepository;
import com.africinvest.erp.service.dealAndCompanyOpportunity.IDealOpportunityListenerService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ITaskOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
//@Transactional(propagation = Propagation.REQUIRES_NEW)
public class DealOpportunityListenerServiceImpl implements IDealOpportunityListenerService {

  private final InvestmentEntityMapper investmentEntityMapper;

  private final DealOpportunityRepository dealOpportunityRepository;

  private final DealMapper dealMapper;

  private final ITaskOpportunityService taskOpportunityService;

  @Override
  public void updateDealsOpportunity(Deal deal) {
    List<DealOpportunity> dealOpportunities = dealOpportunityRepository.findByValidateDeal(deal);

    dealOpportunities.forEach(
        dealOpportunity -> updateOpportunity(dealOpportunity, deal)
    );
  }


  void updateOpportunity(DealOpportunity dealOpportunity, Deal deal) {

    dealMapper.dealToDealOpportunity(dealOpportunity, deal);

    taskOpportunityService.updateDynamicMainTerms(dealOpportunity, deal);

    dealOpportunity.setFirstInvestment(investmentEntityMapper.updateInvestment(dealOpportunity.getFirstInvestment(), deal.getFirstInvestment()));


    if (deal.getCurrency() != null) {
      dealOpportunity.setCurrency(deal.getCurrency());
    }
    if (deal.getExchangeRate() != null) {
      dealOpportunity.setExchangeRate(deal.getExchangeRate());
    }
    if (deal.getInvestmentRange() != null) {
      dealOpportunity.setInvestmentRange(deal.getInvestmentRange());
    }
    if (deal.getCashInAmount() != null) {
      dealOpportunity.setCashInAmount(deal.getCashInAmount());
    }
    if (deal.getCashOutAmount() != null) {
      dealOpportunity.setCashOutAmount(deal.getCashOutAmount());
    }
    dealOpportunity.setCashIn(deal.isCashIn());
    dealOpportunity.setCashOut(deal.isCashOut());

    if (deal.getAsOfDate() != null) {
      dealOpportunity.setAsOfDate(deal.getAsOfDate());
    }

    if (deal.getEqLcy() != null) {
      dealOpportunity.setEqLcy(deal.getEqLcy());
    }

    if (deal.getEqFcy() != null) {
      dealOpportunity.setEqFcy(deal.getEqFcy());
    }

    if (deal.getQuasiEqLcy() != null) {
      dealOpportunity.setQuasiEqLcy(deal.getQuasiEqLcy());
    }
    if (deal.getQuasiEqFcy() != null) {
      dealOpportunity.setQuasiEqFcy(deal.getQuasiEqFcy());
    }

    if (deal.getPremoneyEval() != null) {
      dealOpportunity.setPremoneyEval(deal.getPremoneyEval());
    }

    if (deal.getPostmoneyEval() != null) {
      dealOpportunity.setPostmoneyEval(deal.getPostmoneyEval());
    }
    if (deal.getComments() != null) {
      dealOpportunity.setComments(deal.getComments());
    }

    if (deal.getCoInvQuasiEqLcy() != null) {
      dealOpportunity.setCoInvQuasiEqLcy(deal.getCoInvQuasiEqLcy());
    }

    if (deal.getCoInvQuasiEqFcy() != null) {
      dealOpportunity.setCoInvQuasiEqFcy(deal.getCoInvQuasiEqFcy());
    }


  }
}
