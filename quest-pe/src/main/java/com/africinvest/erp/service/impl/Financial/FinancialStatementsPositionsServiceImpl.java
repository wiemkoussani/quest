package com.africinvest.erp.service.impl.Financial;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.FinancialStatementMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.FinancialPositionStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.repository.financial.FinancialPositionStatementRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.specification.FinancialPositionStatementSpecification;
import com.africinvest.erp.service.Financial.IFinancialStatementsPositionsService;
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
public class FinancialStatementsPositionsServiceImpl implements IFinancialStatementsPositionsService {

  private final FinancialPositionStatementRepository financialPositionStatementRepository;
  private final FundRepository fundRepository;
  private final FinancialStatementMapper financialStatementMapper;
  private List<String> searchFields = new ArrayList<>(Arrays.asList("fund.shortName", "fund.name"));

  @Override
  public FinancialPositionStatementDto saveFinancialPositionStatement(
      FinancialPositionStatementDto financialPositionStatementDto) {
    //Audit Related
    Fund fund = fundRepository.findById(financialPositionStatementDto.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    //end
    FinancialPositionStatement statement = financialStatementMapper.financialPositionStatementDtoToFinancialPositionStatement(
        financialPositionStatementDto);
    statement = financialPositionStatementRepository.save(statement);
    return financialStatementMapper.financialPositionStatementToFinancialPositionStatementDto(
        statement);
  }

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<FinancialPositionStatementDto> getFinancialPositionStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<FinancialPositionStatement> specification = null;
    if (specificationConfig != null) {
      specificationConfig.setSearchFields(searchFields);
      List<Long> fundIds = filter.getFunds().stream().map(FundNameDto::getId).toList();
      specification = Specification.where(
          new EntitySpecification<>(getFinancialPositionStatementSpecification(fundIds),
              specificationConfig));
    }
    List<FinancialPositionStatement> statements = getFinancialPositionStatementPageFromRepository(
        specification,
        pageRequest, filter.getFunds().get(0).getId(), revisionId);
    List<FinancialPositionStatementDto> statementDto = new ArrayList<>();
    for (FinancialPositionStatement statement : statements) {
      statementDto.add(
          financialStatementMapper.financialPositionStatementToFinancialPositionStatementDto(
              statement));
    }
    Long count = countFinancialPositionStatement(specification, filter.getFunds().get(0).getId(),
        revisionId);
    return new ResultListWrapper<>(count, statementDto);
  }

  @Override
  public List<FinancialPositionStatementDto> getFinancialPositionStatementForModel(
          Long fundId) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC");
    Specification<FinancialPositionStatement> specification = Specification.where(
            new EntitySpecification<>(getFinancialPositionStatementSpecification(List.of(fundId)), specificationConfig));

    List<FinancialPositionStatement> statements = getFinancialPositionStatementPageFromRepository(
            specification,
            PageRequest.of(0, Integer.MAX_VALUE), fundId, null);
    List<FinancialPositionStatementDto> statementDto = new ArrayList<>();
    for (FinancialPositionStatement statement : statements) {
      statementDto.add(
              financialStatementMapper.financialPositionStatementToFinancialPositionStatementDto(
                      statement));
    }
    return statementDto;
  }

  private List<FinancialPositionStatement> getFinancialPositionStatementPageFromRepository(
      Specification<FinancialPositionStatement> specification,
      PageRequest pageRequest, Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return financialPositionStatementRepository.findAll(specification, pageRequest).getContent();
    } else {
      return fundRepository.getFundFinancialPositionStatementPageAtSpecificRevision(fundId,
          pageRequest,
          revisionId);
    }
  }

  private Long countFinancialPositionStatement(
      Specification<FinancialPositionStatement> specification,
      Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return financialPositionStatementRepository.count(specification);
    } else {
      return fundRepository.countFundFinancialPositionStatementAtSpecificRevision(fundId,
          revisionId);
    }
  }

  private FinancialPositionStatementSpecification getFinancialPositionStatementSpecification(List<Long> fundIds) {
    return new FinancialPositionStatementSpecification(fundIds);
  }

  @Override
  public FinancialPositionStatementDto getFinancialPositionStatementRevision(Long entityId,
      Integer revisionNumber) {
    FinancialPositionStatement statement = null;
    if (revisionNumber == null) {
      statement = financialPositionStatementRepository.findById(entityId).orElse(null);
    } else {
      statement = financialPositionStatementRepository.findRevision(entityId, revisionNumber).get()
          .getEntity();
    }
    return financialStatementMapper.financialPositionStatementToFinancialPositionStatementDto(
        statement);
  }
}
