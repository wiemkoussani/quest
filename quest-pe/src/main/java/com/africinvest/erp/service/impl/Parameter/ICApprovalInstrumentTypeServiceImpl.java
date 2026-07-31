package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.ICApprovalMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.ConfigurableOverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.parameter.ConfigurableOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Parameter.IICApprovalInstrumentTypeService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.google.common.collect.Sets;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ICApprovalInstrumentTypeServiceImpl implements IICApprovalInstrumentTypeService {

  final ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository;
  final ParameterRepository parameterRepository;
  private final ICApprovalMapper icApprovalMapper;
  private final ParameterMapper parameterMapper;
  private final OverviewFieldsRepository overviewFieldsRepository;

  private final IParameterService parameterService;

  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository;

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository;

  @Override
  @Transactional
  public ICApprovalInstrumentType saveICApprovalInstrumentType(ICApprovalInstrumentTypeDto dto) {
    ICApprovalInstrumentType instrument = icApprovalMapper.icApprovalInstrumentTypeDtoToICApprovalInstrumentType(
        dto);
    ICApprovalInstrumentType savedInstrument = icApprovalInstrumentTypeRepository.save(instrument);
    savedInstrument.getSubInstrumentType().clear();
    if (dto.getSubInstrumentType() != null) {
      Set<Parameter> subInstruments = new HashSet<>();
      Parameter subInst;
      for (ParameterDto param : dto.getSubInstrumentType()) {
        subInst = parameterMapper.parameterDtoToParameter(param);
        subInst.setType(ParameterTypeEnum.SUB_IC_APPROVAL_INSTRUMENT_TYPE);
        subInstruments.add(subInst);
      }
      savedInstrument.setSubInstrumentType(
          Sets.newHashSet(parameterRepository.saveAll(subInstruments)));
    }
    return icApprovalInstrumentTypeRepository.save(savedInstrument);
  }

  @Override
  public void deleteIcApprovalInstrumentType(List<Long> ids) {
    icApprovalInstrumentTypeRepository.deleteICApprovalInstrumentType(ids);
    deleteRelatedEnvironmentOverviewFields(ConfigurableOverviewFieldsEnum.IC_APPROVAL, ids);
    parameterService.deleteRelatedOverviewFields(ConfigurableOverviewFieldsEnum.IC_APPROVAL, ids);
  }

  private void deleteRelatedEnvironmentOverviewFields(ConfigurableOverviewFieldsEnum keyDate, List<Long> ids) {
    List<ConfigurableOverviewFields> configurableFieldList = configurableOverviewFieldsRepository
        .findByTypeAndParameterIdIn(keyDate,
            ids);
    List<Long> environmentOverviewFieldsIdsToBeDeleted = configurableFieldList.stream()
        .map(configurableOverviewFields -> configurableOverviewFields.getEnvironmentOverviewFields() != null
            ? configurableOverviewFields.getEnvironmentOverviewFields().getId() : null)
        .filter(Objects::nonNull)
        .toList();
    environmentOverviewFieldsRepository.deleteAllById(environmentOverviewFieldsIdsToBeDeleted);
  }

  public Page getInstrumentTypeByEntityRevision(Long entityId, int page, int itemPerPage) {
    Optional<ICApprovalInstrumentType> icApprovalInstrumentType = icApprovalInstrumentTypeRepository.findById(
        entityId);
    Revisions<Integer, ICApprovalInstrumentType> revision = icApprovalInstrumentTypeRepository.findRevisions(
        icApprovalInstrumentType.get().getId());
    List<Revision> list = new ArrayList<>();
    int i = 0;
    for (Revision<Integer, ICApprovalInstrumentType> revision1 : revision.getContent()) {
      if (i == 0) {
        list.add(revision1);
      } else {
        if (revision1.getEntity().getValue()
            .equals(revision.getContent().get(i - 1).getEntity().getValue()) && (
            revision1.getEntity().isHasFcy() == revision.getContent().get(i - 1).getEntity()
                .isHasFcy())) {
          i++;
          continue;
        } else if ((!revision1.getEntity().getValue()
            .equals(revision.getContent().get(i - 1).getEntity().getValue())) || (
            revision1.getEntity().isHasFcy() != revision.getContent().get(i - 1).getEntity()
                .isHasFcy())) {
          list.add(revision1);
        }
      }
      i++;
    }
    final Page result;
    if (revision.isEmpty() || revision == null) {
      result = new PageImpl<>(new ArrayList<Revision>(), PageRequest.of(page, itemPerPage),
          list.size());
    } else {
      List<Revision> userSubList = list.subList(itemPerPage * (page),
          Math.min(itemPerPage * (page + 1), (list.size())));
      result = new PageImpl<>(userSubList, PageRequest.of(page, itemPerPage), list.size());
    }
    return result;
  }

  @Override
  public Page getInstrumentTypeByEntityRevision(Long entityId, Pageable pageable) {
    return getInstrumentTypeByEntityRevision(entityId, pageable.getPageNumber(), pageable.getPageSize());
  }

  ;

}
