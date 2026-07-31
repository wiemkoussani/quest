package com.africinvest.erp.service.impl.grantmanagement;

import static com.africinvest.erp.service.impl.grantmanagement.imports.GrantImportUtils.GENERAL_INFOS_SHEET_INDEX;
import static com.africinvest.erp.service.impl.grantmanagement.imports.GrantImportUtils.getGrantTypeFromCell;
import static com.africinvest.erp.service.impl.grantmanagement.imports.GrantImportUtils.getSheet;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.grantmanagement.FtiGrantMapper;
import com.africinvest.erp.converters.mappers.grantmanagement.UnlockRequestHistoryMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.parameter.BenefitNameType;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.FtiGrantDto;
import com.africinvest.erp.dto.grantmanagement.FtiGrantFilterDto;
import com.africinvest.erp.dto.grantmanagement.GrantDatesDto;
import com.africinvest.erp.dto.grantmanagement.UnlockRequestHistoryDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.repository.parameter.GrantBenefitNameTypeRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.impl.grantmanagement.imports.FolderService;
import com.africinvest.erp.service.impl.grantmanagement.imports.GrantImportUtils;
import java.util.*;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@AllArgsConstructor
@Service
public class FtiGrantServiceImpl implements IFtiGrantService {

  private static final int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
  private static final int BENEFIT_NAME_ROW_INDEX = 22;
  private static final int GRANT_TYPE_ENUM_LENGTH = 6;


  private final List<String> searchFields = new ArrayList<>(
      Arrays.asList(
          "promoter.firstName",
          "project.company.name",
          "project.declarationDepositCertificateNumber",
          "benefitGrantDecisionNumber")
  );

  private final GrantRepository grantRepository;
  private final GrantBenefitNameTypeRepository grantBenefitNameTypeRepository;
  private final FtiGrantMapper ftiGrantMapper;
  private final IUnlockRequestRepository iUnlockRequestRepository;
  private final UnlockRequestHistoryMapper unlockRequestHistoryMapper;
  private final FolderService folderService;
  private final IImportExceptionHistoryService importExceptionsHistoryService;

  @Override
  public List<FtiGrantDto> getFtiGrants() {
    List<FtiGrant> grants = grantRepository.findAllByOrderByIdDesc();
    return ftiGrantMapper.ftiGrantListtoFtiGrantDtoList(grants);
  }

  public List<FtiGrantDto> getFtiGrantsBySpecification(Specification<FtiGrant> specification, PageRequest pageRequest) {
    List<FtiGrant> grants = grantRepository.findAll(specification, pageRequest).getContent();
    return ftiGrantMapper.ftiGrantListtoFtiGrantDtoList(grants);
  }

  @Override
  public List<FtiGrantDto> getFtiGrantsByPromoter(Long id) {
    List<FtiGrant> grants = grantRepository.findByPromoter_Id(id);
    return ftiGrantMapper.ftiGrantListtoFtiGrantDtoList(grants);
  }

  @Override
  public List<UnlockRequestHistoryDto> getFtiGrantsUnlockRequests(Long id) {
    FtiGrant ftiGrant = grantRepository.findFtiGrantById(id);
    List<UnlockRequestHistory> unlockRequestHistoryList = iUnlockRequestRepository.findByGrant_Id(id);
    List<UnlockRequestHistoryDto> dtos = unlockRequestHistoryMapper.unlockRequestHistoryListToUnlockRequestHistoryDtoList(
        unlockRequestHistoryList);
    dtos.forEach(dto -> dto.setRelatedGrantBenefitName(ftiGrant.getBenefitName()));
    return dtos;
  }

  @Override
  public GrantDatesDto getFtiGrantsDates(Long id) {
    GrantDatesDto grantDates = new GrantDatesDto();
    grantDates.setFinishDays(convertDateSetToTimestampList(grantRepository.findFinishDaysById(id)));
    grantDates.setFirstRequestInitiationDays(convertDateSetToTimestampList(grantRepository.findFirstRequestInitiationDaysById(id)));
    grantDates.setSecondRequestInitiationDays(convertDateSetToTimestampList(grantRepository.findSecondRequestInitiationDaysById(id)));
    return grantDates;
  }

  @Override
  @Transactional
  public ResultListWrapper<FtiGrantDto> getFtiGrantsPage(FtiGrantFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<FtiGrant> specification = Specification
        .where(new EntitySpecification<>(specificationConfig));
    List<FtiGrantDto> grantDtoList = getFtiGrantsBySpecification(specification, pageRequest);
    Long count = grantRepository.count(specification);
    return new ResultListWrapper<>(count, orderGrantListByIdDesc(grantDtoList));
  }

  @Override
  public ResultListWrapper<FtiGrantDto> getFtiGrantsPageByPromoter(FtiGrantFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long promoterId) {
    Long count = (long) getFtiGrantsByPromoter(promoterId).size();
    return new ResultListWrapper<>(count, getFtiGrantsByPromoter(promoterId));
  }

  @Override
  public List<FtiGrantDto> getFtiGrantsByProject(Long id) {
    return ftiGrantMapper.ftiGrantListtoFtiGrantDtoList(grantRepository.findByProject_Id(id));
  }


  @Override
  public List<FtiGrantDto> getByStatus(GrantStatusEnum status) {
    List<FtiGrant> grants = grantRepository.findByStatusOrderByIdDesc(status);
    return ftiGrantMapper.ftiGrantListtoFtiGrantDtoList(grants);
  }

  @Override
  public FtiGrantDto getByUnlockRequestHistory(Long id) {
    return ftiGrantMapper.ftiGranttoFtiGrantDto(grantRepository.findGrantByUnlockRequestId(id));
  }

  @Override
  public ResultListWrapper<FtiGrantDto> getFtiGrantsPageByProject(FtiGrantFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long projectId) {
    Long count = (long) getFtiGrants().size();
    return new ResultListWrapper<>(count, getFtiGrantsByProject(projectId));
  }


  private List<Long> convertDateSetToTimestampList(Set<Date> dateSet) {
    List<Long> timestampList = new ArrayList<>();
    for (Date date : dateSet) {
      timestampList.add(date.getTime());
    }
    return timestampList;
  }

  public List<FtiGrantDto> orderGrantListByIdDesc(List<FtiGrantDto> grantDtoList) {
    grantDtoList.sort(Comparator.comparingLong(FtiGrantDto::getId).reversed());
    return grantDtoList;
  }

  @Override
  public Optional<FtiGrant> getExistingGrantIfExist(String filePath, GrantStatusEnum status) {
    String benefitDecisionNumber = "";
    GrantTypeEnum grantType;
    String grantCode = folderService.getGrantCodeFromFolderName(status);
    try {
      benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException rq) {
      importExceptionsHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
          ImportTypeEnum.PRIORITY_SECTORS, filePath);
      throw new RequiredFieldEmptyException("required field benefit decision number empty");
    }
    try {
      grantType = this.getGrantType(filePath, status);
    } catch (ParameterNotFoundException p) {
      throw new ParameterNotFoundException("parameter benefit name not found");
    } catch (DuplicatedParameterException dp) {
      throw new DuplicatedParameterException("parameter benefit name duplicated");
    }
    return grantRepository.findByFolderNameAndBenefitGrantDecisionNumberAndBenefitName(grantCode, benefitDecisionNumber, grantType);
  }

  @Override
  public FtiGrantDto getGrantById(Long id) {
    return ftiGrantMapper.ftiGranttoFtiGrantDto(grantRepository.findFtiGrantById(id));
  }

  @Override
  public GrantTypeEnum getBenefitName(String filePath, GrantStatusEnum status) {
    GrantTypeEnum benefitName;
    try {
      benefitName = this.getGrantType(filePath, status);
    } catch (ParameterNotFoundException p) {
      throw new ParameterNotFoundException("parameter benefit name not found");
    } catch (DuplicatedParameterException dp) {
      throw new DuplicatedParameterException("parameter benefit name duplicated");
    }
    return benefitName;
  }

  @Override
  public GrantTypeEnum getGrantType(String filePath, GrantStatusEnum status)
      throws ParameterNotFoundException, DuplicatedParameterException {
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    if (sheet != null) {
      String grantType = getGrantTypeFromCell(sheet);
      List<BenefitNameType> grantParameter = grantBenefitNameTypeRepository.findByValueAndActiveTrue(grantType);
      if (!grantParameter.isEmpty()) {
        if (grantParameter.size() == 1) {
          for (int i = 0; i < GRANT_TYPE_ENUM_LENGTH; i++) {
            if (grantParameter.get(0).getType().value.equalsIgnoreCase(GrantTypeEnum.values()[i].value)) {
              return GrantTypeEnum.values()[i];
            }
          }
        } else {
          importExceptionsHistoryService.save(
              importExceptionsHistoryService.createDuplicatedParameterException(status, BENEFIT_NAME_ROW_INDEX,
                  ImportTypeEnum.PRIORITY_SECTORS, filePath));
          throw new DuplicatedParameterException("Duplicated Parameter Benefit Name with value = " + grantType);
        }
      } else {
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createParameterNotFoundException(status, BENEFIT_NAME_ROW_INDEX, ImportTypeEnum.PRIORITY_SECTORS,
                filePath));
        throw new ParameterNotFoundException("Parameter Benefit Name not found with value = " + grantType);
      }
    }
    return null;
  }
}
