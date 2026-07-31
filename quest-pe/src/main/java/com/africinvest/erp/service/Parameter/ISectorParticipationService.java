package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.parameter.SectorParticipationTree;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface ISectorParticipationService {

  @Transactional
  SectorParticipationTree constructSectorParticipationTree(
      List<FundCashflow> investorDealsCashflows, boolean summingToEuro);

  @Transactional
  List<EntityParticipationOverallSimulationDto> constructSectorParticipationIRRTree(
      List<Deal> deals)
      throws IllegalStatementException;
}
