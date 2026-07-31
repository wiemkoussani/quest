package com.africinvest.erp.service.impl.Financial;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.FinancialStatementMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.financial.ChangesInNetAssetsStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.ChangesInNetAssetsStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.repository.financial.ChangesInNetAssetsStatementRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.specification.ChangesInNetAssetsStatementSpecification;
import com.africinvest.erp.service.Financial.IFinancialChangesInNetAssetsStatementService;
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
public class FinancialChangesInNetAssetsStatementServiceImpl implements IFinancialChangesInNetAssetsStatementService {

  private final ChangesInNetAssetsStatementRepository changesInNetAssetsStatementRepository;

  private final FundRepository fundRepository;
  private final FinancialStatementMapper financialStatementMapper;
  private List<String> searchFields = new ArrayList<>(Arrays.asList("fund.shortName", "fund.name"));

  @Override
  public ChangesInNetAssetsStatementDto saveChangesInNetAssetsStatement(
      ChangesInNetAssetsStatementDto changesInNetAssetsStatementDto) {
    //Audit Related
    Fund fund = fundRepository.findById(changesInNetAssetsStatementDto.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    //end
    ChangesInNetAssetsStatement statement = financialStatementMapper.changesInNetAssetsStatementDtoToChangesInNetAssetsStatement(
        changesInNetAssetsStatementDto);
    statement = changesInNetAssetsStatementRepository.save(statement);
    return financialStatementMapper.changesInNetAssetsStatementToChangesInNetAssetsStatementDto(
        statement);
  }

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<ChangesInNetAssetsStatementDto> getChangesInNetAssetsStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<ChangesInNetAssetsStatement> specification = null;
    if (specificationConfig != null) {
      specificationConfig.setSearchFields(searchFields);
      List<Long> fundIds = filter.getFunds().stream().map(FundNameDto::getId).toList();
      specification = Specification.where(
          new EntitySpecification<>(getChangesInNetAssetsStatementSpecification(fundIds),
              specificationConfig));
    }
    List<ChangesInNetAssetsStatement> statements = getChangesInNetAssetsStatementPageFromRepository(
        specification, pageRequest, filter.getFunds().get(0).getId(), revisionId);
    List<ChangesInNetAssetsStatementDto> statementDto = new ArrayList<>();
    for (ChangesInNetAssetsStatement statement : statements) {
      statementDto.add(
          financialStatementMapper.changesInNetAssetsStatementToChangesInNetAssetsStatementDto(
              statement));
    }
    Long count = countChangesInNetAssetsStatement(specification, filter.getFunds().get(0).getId(),
        revisionId);
    return new ResultListWrapper<>(count, statementDto);
  }


  @Override
  public List<ChangesInNetAssetsStatementDto> getChangesInNetAssetsStatementForModel(Long fundId) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id","DESC");
      specificationConfig.setSearchFields(searchFields);
      Specification<ChangesInNetAssetsStatement>specification = Specification.where(
              new EntitySpecification<>(getChangesInNetAssetsStatementSpecification(List.of(fundId)),
                      specificationConfig));
    List<ChangesInNetAssetsStatement> statements = getChangesInNetAssetsStatementPageFromRepository(
            specification, PageRequest.of(0, Integer.MAX_VALUE), fundId, null);
    List<ChangesInNetAssetsStatementDto> statementDto = new ArrayList<>();
    for (ChangesInNetAssetsStatement statement : statements) {
      statementDto.add(
              financialStatementMapper.changesInNetAssetsStatementToChangesInNetAssetsStatementDto(
                      statement));
    }

    return statementDto;
  }


  private List<ChangesInNetAssetsStatement> getChangesInNetAssetsStatementPageFromRepository(
      Specification<ChangesInNetAssetsStatement> specification,
      PageRequest pageRequest, Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return changesInNetAssetsStatementRepository.findAll(specification, pageRequest).getContent();
    } else {
      return fundRepository.getFundChangesInNetAssetsStatementPageAtSpecificRevision(fundId,
          pageRequest,
          revisionId);
    }
  }

  private Long countChangesInNetAssetsStatement(
      Specification<ChangesInNetAssetsStatement> specification,
      Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return changesInNetAssetsStatementRepository.count(specification);
    } else {
      return fundRepository.countChangesInNetAssetsStatementAtSpecificRevision(fundId,
          revisionId);
    }
  }

  private ChangesInNetAssetsStatementSpecification getChangesInNetAssetsStatementSpecification(List<Long> fundIds) {

    return new ChangesInNetAssetsStatementSpecification(fundIds);
  }

  @Override
  public ChangesInNetAssetsStatementDto getChangesInNetAssetsStatementRevision(Long entityId,
                                                                               Integer revisionNumber) {
    ChangesInNetAssetsStatement statement = null;
    if (revisionNumber == null) {
      statement = changesInNetAssetsStatementRepository.findById(entityId).orElse(null);
    } else {
      statement = changesInNetAssetsStatementRepository.findRevision(entityId, revisionNumber).get()
          .getEntity();
    }
    return financialStatementMapper.changesInNetAssetsStatementToChangesInNetAssetsStatementDto(
        statement);
  }
}
