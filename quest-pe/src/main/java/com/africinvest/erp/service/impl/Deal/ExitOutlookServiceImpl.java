package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ExitMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.domain.company.ExpectedExitsOutlook;
import com.africinvest.erp.domain.company.TodoItem;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.ExitTerm;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.company.ExitOutlookDto;
import com.africinvest.erp.dto.company.TodoItemDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ExitTermDto;
import com.africinvest.erp.dto.deal.ExitTermParameters;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.ExitOutlookRepository;
import com.africinvest.erp.repository.company.TodoItemRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.ExitTermRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deal.IExitOutlookService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExitOutlookServiceImpl implements IExitOutlookService {

  private final IParameterTypesService parameterTypesService;
  private final ExitOutlookRepository exitOutlookRepo;
  private final ExitTermRepository exitTermRepo;
  private final TodoItemRepository todoItemRepository;
  private final DealRepository dealRepository;
  private final IParameterService paramService;
  private final ParameterMapper parameterMapper;
  private final ISubmittedFormService submittedFormService;
  private final IDealService dealService;
  private final AuditUtils auditUtils;
  private final ExitMapper exitMapper;
  private final DocumentMapper documentMapper;

  @Override
  @Transactional
  public ExitOutlookDto saveExitOutlook(Long dealId, ExitOutlookDto dto)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      auditUtils.activateDealAudit(deal);
      ExitOutlook dealExit = exitOutlookRepo.findByDealId(dealId);
      ExitOutlook exit = exitMapper.exitOutlookDtoToExitOutlook(dto);
      if (dealExit != null) {
        exit.setId(dealExit.getId());
      }
      exit.setDeal(deal);
      // Save Submitted Form :
      if (dto.getSubmittedCustomFields() != null) {
        SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(
            dto.getSubmittedCustomFields());
        exit.setSubmittedCustomFields(submittedForm);
      }

      ExitOutlook exitDom = exitOutlookRepo.save(exit);

      if (exitDom.getNextStep() != null) {
        exitDom.getNextStep().clear();
        for (TodoItemDto todoItemDto : dto.getNextStep()) {
          TodoItem toDoItem = new TodoItem();
          if (todoItemDto.getId() != null) {
            toDoItem.setId(todoItemDto.getId());
          }
          if (todoItemDto.getAction() != null) {
            toDoItem.setAction(todoItemDto.getAction());
          }
          toDoItem.setDone(todoItemDto.isDone());
          exitDom.getNextStep().add(toDoItem);
        }
        todoItemRepository.saveAll(exitDom.getNextStep());
      }

      exitDom.getExpectedExitsOne().clear();
      List<Parameter> expectedExitsOne = new ArrayList<>();
      dto.getExpectedExitsOne()
          .forEach(type -> expectedExitsOne.add(parameterMapper.parameterDtoToParameter(type)));
      exitDom.setExpectedExitsOne(expectedExitsOne);

      exitDom.getExpectedExitsTwo().clear();
      List<Parameter> expectedExitsTwo = new ArrayList<>();
      dto.getExpectedExitsTwo()
          .forEach(type -> expectedExitsTwo.add(parameterMapper.parameterDtoToParameter(type)));
      exitDom.setExpectedExitsTwo(expectedExitsTwo);

      exitDom.getExpectedExitsOutlookList().clear();
      List<ExpectedExitsOutlook> expectedExitsOutlookList = new ArrayList<>();
      dto.getExpectedExitOutlookList()
          .forEach(elt -> expectedExitsOutlookList.add(
              exitMapper.expectedExitOutlookDtoToExpectedExitOutlook(elt)));
      exitDom.setExpectedExitsOutlookList(expectedExitsOutlookList);
      exitDom = exitOutlookRepo.save(exitDom);
      return exitMapper.exitOutlookToExitOutlookDto(exitDom);
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public ExitOutlookDto getExitOutlook(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    ExitOutlookDto exitDto = null;
    if (deal != null) {
      ExitOutlook exitDom = findExitOutlookFromRepository(dealId, revisionId);
      if (exitDom != null) {
        exitDto = exitMapper.exitOutlookToExitOutlookDto(exitDom);
      }
    } else {
      throw new DealNotFoundException();
    }
    return exitDto;
  }

  ExitOutlook findExitOutlookFromRepository(Long dealId, Integer revisionId) {
    if (revisionId == null) {
      return exitOutlookRepo.findByDealId(dealId);
    } else {
      return dealRepository.findDealExitOutlookAtSpecificRevision(dealId, revisionId);
    }
  }

  @Override
  public List<ParameterDto> getExitTypes() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.EXIT_TYPE);
  }

  @Override
  @Transactional
  public ExitTermDto saveExitTerm(Long dealId, ExitTermDto dto) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    ExitTerm exit;
    if (deal != null) {
      exit = exitMapper.exitTermDtoToExitTerm(dto);
      exit.getDocuments().clear();
      if (dto.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : dto.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documents.add(document);
        }
        exit.getDocuments().addAll(documents);
      }

      exit = exitTermRepo.save(exit);
      deal.setExitTerm(exit);
      dealRepository.save(deal);
    } else {
      throw new DealNotFoundException();
    }
    return exitMapper.exitTermToExitTermDto(exit);
  }

  @Override
  @Transactional
  public ExitTermDto getExitTerm(Long dealId) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    ExitTermDto exitDto = null;
    if (deal != null) {
      ExitTerm exitDom = deal.getExitTerm();
      if (exitDom != null) {
        exitDto = exitMapper.exitTermToExitTermDto(exitDom);
      }
    } else {
      throw new DealNotFoundException();
    }
    return exitDto;
  }

  @Override
  public ExitTermParameters getExitTermParameters() {
    ExitTermParameters param = new ExitTermParameters();
    param.setCurrencies(paramService.getCurrencies());
    param.setExitTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.EXIT_TYPE));
    return param;
  }

}
