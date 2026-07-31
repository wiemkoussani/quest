package com.africinvest.erp.service.impl.Financial;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.FinancialStatementMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.financial.CashflowsStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.CashflowsStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.repository.financial.CashflowsStatementRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.specification.CashflowsStatementSpecification;
import com.africinvest.erp.service.Financial.IFinancialStatementsCashFlowService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialStatementsCashFlowServiceImpl implements IFinancialStatementsCashFlowService {

  private final CashflowsStatementRepository cashflowsStatementRepository;
  private final FundRepository fundRepository;
  private final FinancialStatementMapper financialStatementMapper;
  private List<String> searchFields = new ArrayList<>(Arrays.asList("fund.shortName", "fund.name"));

  @Override
  public CashflowsStatementDto saveCashflowsStatement(CashflowsStatementDto cashflowsStatementDto) {
    //Audit Related
    Fund fund = fundRepository.findById(cashflowsStatementDto.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    //end
    CashflowsStatement statement = financialStatementMapper.cashflowsStatementDtoToCashflowsStatement(
        cashflowsStatementDto);
    statement = cashflowsStatementRepository.save(statement);
    return financialStatementMapper.cashflowsStatementToCashflowsStatementDto(statement);
  }

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<CashflowsStatementDto> getCashflowsStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<CashflowsStatement> specification = null;
    if (specificationConfig != null) {
      specificationConfig.setSearchFields(searchFields);
      List<Long> fundIds = filter.getFunds().stream().map(FundNameDto::getId).toList();
      specification = Specification.where(
          new EntitySpecification<>(getCashflowsStatementSpecification(fundIds),
              specificationConfig));
    }
    List<CashflowsStatement> statements = getCashflowsStatementPageFromRepository(specification,
        pageRequest, filter.getFunds().get(0).getId(), revisionId);
    List<CashflowsStatementDto> statementDto = new ArrayList<>();
    for (CashflowsStatement statement : statements) {
      statementDto.add(
          financialStatementMapper.cashflowsStatementToCashflowsStatementDto(statement));
    }
    Long count = countCashflowsStatement(specification, filter.getFunds().get(0).getId(),
        revisionId);
    return new ResultListWrapper<>(count, statementDto);
  }

  @Override
  public List<CashflowsStatementDto> getCashflowsStatementForModel(Long fundId) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id","DESC");
    Specification<CashflowsStatement> specification = Specification.where(
              new EntitySpecification<>(getCashflowsStatementSpecification(List.of(fundId)),
                      specificationConfig));

    List<CashflowsStatement> statements = getCashflowsStatementPageFromRepository(specification,
            PageRequest.of(0, Integer.MAX_VALUE),fundId, null);
    List<CashflowsStatementDto> statementDto = new ArrayList<>();
    for (CashflowsStatement statement : statements) {
      statementDto.add(
              financialStatementMapper.cashflowsStatementToCashflowsStatementDto(statement));
    }

    return statementDto;
  }

  private List<CashflowsStatement> getCashflowsStatementPageFromRepository(
      Specification<CashflowsStatement> specification,
      PageRequest pageRequest, Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return cashflowsStatementRepository.findAll(specification, pageRequest).getContent();
    } else {
      return fundRepository.getFundCashflowsStatementPageAtSpecificRevision(fundId,
          pageRequest,
          revisionId);
    }
  }

  private Long countCashflowsStatement(
      Specification<CashflowsStatement> specification,
      Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return cashflowsStatementRepository.count(specification);
    } else {
      return fundRepository.countCashflowsStatementAtSpecificRevision(fundId,
          revisionId);
    }
  }

  private CashflowsStatementSpecification getCashflowsStatementSpecification(List<Long> fundIds) {
    return new CashflowsStatementSpecification(fundIds);
  }

  @Override
  public CashflowsStatementDto getCashflowsStatementRevision(Long entityId,
      Integer revisionNumber) {
    CashflowsStatement statement = null;
    if (revisionNumber == null) {
      statement = cashflowsStatementRepository.findById(entityId).orElse(null);
    } else {
      statement = cashflowsStatementRepository.findRevision(entityId, revisionNumber).get()
          .getEntity();
    }
    return financialStatementMapper.cashflowsStatementToCashflowsStatementDto(statement);
  }
}
