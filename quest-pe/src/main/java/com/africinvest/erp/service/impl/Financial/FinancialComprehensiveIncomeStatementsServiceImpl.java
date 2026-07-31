package com.africinvest.erp.service.impl.Financial;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.FinancialStatementMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.ComprehensiveIncomeStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.repository.financial.ComprehensiveIncomeStatementRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.specification.ComprehensiveIncomeStatementSpecification;
import com.africinvest.erp.service.Financial.IFinancialComprehensiveIncomeStatementsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancialComprehensiveIncomeStatementsServiceImpl implements IFinancialComprehensiveIncomeStatementsService {


  private final ComprehensiveIncomeStatementRepository comprehensiveIncomeStatementRepository;

  private final FundRepository fundRepository;

  private final FinancialStatementMapper financialStatementMapper;
  private List<String> searchFields = new ArrayList<>(Arrays.asList("fund.shortName", "fund.name"));

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<ComprehensiveIncomeStatementDto> getComprehensiveIncomeStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<ComprehensiveIncomeStatement> specification = null;
    if (specificationConfig != null) {
      specificationConfig.setSearchFields(searchFields);
      List<Long> fundIds= filter.getFunds().stream().map(FundNameDto::getId).toList();
      specification = Specification.where(
          new EntitySpecification<>(getComprehensiveIncomeStatementSpecification(fundIds),
              specificationConfig));
    }
    List<ComprehensiveIncomeStatement> statements = getComprehensiveIncomeStatementPageFromRepository(
        specification,
        pageRequest, filter.getFunds().get(0).getId(), revisionId);
    List<ComprehensiveIncomeStatementDto> statementDto = new ArrayList<>();
    for (ComprehensiveIncomeStatement statement : statements) {
      statementDto.add(
          financialStatementMapper.comprehensiveIncomeStatementToComprehensiveIncomeStatementDto(
              statement));
    }
    Long count = countComprehensiveIncomeStatement(specification,
        filter.getFunds().get(0).getId(), revisionId);
    return new ResultListWrapper<>(count, statementDto);
  }

  @Override
  public List<ComprehensiveIncomeStatementDto> getComprehensiveIncomeStatementForModel(Long fundId) {

    SpecificationConfig specificationConfig = new SpecificationConfig("id","DESC");
    Specification<ComprehensiveIncomeStatement> specification = Specification.where(
              new EntitySpecification<>(getComprehensiveIncomeStatementSpecification(List.of(fundId)),
                      specificationConfig));

    List<ComprehensiveIncomeStatement> statements = getComprehensiveIncomeStatementPageFromRepository(
            specification,
            PageRequest.of(0, Integer.MAX_VALUE), fundId, null);
    List<ComprehensiveIncomeStatementDto> statementDto = new ArrayList<>();
    for (ComprehensiveIncomeStatement statement : statements) {
      statementDto.add(
              financialStatementMapper.comprehensiveIncomeStatementToComprehensiveIncomeStatementDto(
                      statement));
    }

    return statementDto;
  }

  private List<ComprehensiveIncomeStatement> getComprehensiveIncomeStatementPageFromRepository(
      Specification<ComprehensiveIncomeStatement> specification,
      PageRequest pageRequest, Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return comprehensiveIncomeStatementRepository.findAll(specification, pageRequest)
          .getContent();
    } else {
      return fundRepository.getFundComprehensiveIncomeStatementPageAtSpecificRevision(fundId,
          pageRequest,
          revisionId);
    }
  }

  private Long countComprehensiveIncomeStatement(
      Specification<ComprehensiveIncomeStatement> specification,
      Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return comprehensiveIncomeStatementRepository.count(specification);
    } else {
      return fundRepository.countComprehensiveIncomeStatemenAtSpecificRevision(fundId,
          revisionId);
    }
  }

  private ComprehensiveIncomeStatementSpecification getComprehensiveIncomeStatementSpecification(
      List<Long> fundIds) {
    return new ComprehensiveIncomeStatementSpecification(fundIds);
  }

  @Override
  public ComprehensiveIncomeStatementDto saveComprehensiveIncomeStatement(
      ComprehensiveIncomeStatementDto comprehensiveIncomeStatementDto) {
    //Audit Related
    Fund fund = fundRepository.findById(comprehensiveIncomeStatementDto.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    //end
    ComprehensiveIncomeStatement statement = financialStatementMapper.comprehensiveIncomeStatementDtoToComprehensiveIncomeStatement(
        comprehensiveIncomeStatementDto);
    statement = comprehensiveIncomeStatementRepository.save(statement);
    return financialStatementMapper.comprehensiveIncomeStatementToComprehensiveIncomeStatementDto(
        statement);
  }

  @Override
  public ComprehensiveIncomeStatementDto getComprehensiveIncomeStatementRevision(Long entityId,
                                                                                 Integer revisionNumber) {
    ComprehensiveIncomeStatement statement = null;
    if (revisionNumber == null) {
      statement = comprehensiveIncomeStatementRepository.findById(entityId).orElse(null);
    } else {
      statement = comprehensiveIncomeStatementRepository.findRevision(entityId, revisionNumber)
          .get().getEntity();
    }
    return financialStatementMapper.comprehensiveIncomeStatementToComprehensiveIncomeStatementDto(
        statement);
  }
}
