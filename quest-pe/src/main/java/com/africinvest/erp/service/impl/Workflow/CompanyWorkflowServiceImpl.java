package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.workflow.CompanyStatusDefinition;
import com.africinvest.erp.dto.company.CompanyStatusDefinitionDto;
import com.africinvest.erp.repository.workflow.CompanyStatusConfigRepository;
import com.africinvest.erp.repository.workflow.CompanyStatusDefinitionRepository;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.erp.service.Workflow.ICompanyWorkflowService;
import com.africinvest.erp.service.impl.dealAndCompany.CompanyStatusUpdateTask;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyWorkflowServiceImpl implements ICompanyWorkflowService {

  private final CompanyStatusDefinitionRepository companyStatusDefinitionRepository;

  private final CompanyStatusConfigRepository companyStatusConfigRepository;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;

  @SuppressWarnings("Duplicates")
  @Override
  @Transactional
  public CompanyStatusDefinitionDto updateCompanyStatusConfiguration(
      CompanyStatusDefinitionDto companyStatusDefinitionDtoReq) throws NullPointerException {
    CompanyStatusDefinition companyStatusDefinitionReq = saveCompanyStatusConfiguration(companyStatusDefinitionDtoReq);
    new Thread(new CompanyStatusUpdateTask(dynamicDealLifeCycleService)).start();
    return workflowDefinitionMapper.companyStatusDefinitionToCompanyStatusDefinitionDto(
        companyStatusDefinitionReq);
  }

  public CompanyStatusDefinition saveCompanyStatusConfiguration(CompanyStatusDefinitionDto companyStatusDefinitionDtoReq)
      throws NullPointerException {
    if (companyStatusDefinitionDtoReq == null) {
      throw new NullPointerException();
    }
    CompanyStatusDefinition companyStatusDefinitionReq = workflowDefinitionMapper.
        companyStatusDefinitionDtoToCompanyStatusDefinition(companyStatusDefinitionDtoReq);

    companyStatusConfigRepository.saveAll(companyStatusDefinitionReq.getCompanyStatusConfigList());
    companyStatusDefinitionRepository.save(companyStatusDefinitionReq);
    return companyStatusDefinitionReq;

  }

  @SuppressWarnings("Duplicates")

  @Override
  public CompanyStatusDefinitionDto getLastCompanyStatusDefinition()
      throws NullPointerException {
    CompanyStatusDefinition companyStatusDefinition = companyStatusDefinitionRepository.findFirst1ByOrderByCreationDateDesc();
    if (companyStatusDefinition == null) {
      throw new NullPointerException();
    }
    return workflowDefinitionMapper.companyStatusDefinitionToCompanyStatusDefinitionDto(
        companyStatusDefinition);
  }
}
