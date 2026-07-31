package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.DealSourceMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealSource;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.deal.DealSourceDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealSourceRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.Deal.IDealSourceService;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealSourceServiceImpl implements IDealSourceService {

  private final DealSourceRepository dealSourceRepository;
  private final DealRepository dealRepository;
  private final DealSourceMapper dealSourceMapper;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final ContactRepository contactRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Override
  public Set<DealSourceDto> getDealSourcesByDealId(Long dealId) {
    return dealSourceRepository.findByDealId(dealId).stream()
        .map(dealSourceMapper::dealSourceToDealSourceDto)
        .collect(Collectors.toSet());
  }

  @Override
  @Transactional
  public DealSourceDto saveDealSourceAndUpdateDeal(Long dealId, DealSourceDto dealSourceDto) {

    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndDeal_IdAndLinkTypeAndTypeIdentifier(
            dealSourceDto.getSource().getId(),
            dealId,
            LinkTypeScopeEnum.STAKEHOLDER.getLabelKey(),
            "DEALSOURCE");
    if (savedDynamicLink == null) {

      Optional<Deal> dealOptional = dealRepository.findById(dealId);

      Optional<AfricinvestEntitySummary> entitySummaryOptional =
          africinvestEntitySummaryRepository.findById(dealSourceDto.getSource().getId());

      if (dealOptional.isPresent() && entitySummaryOptional.isPresent()) {
        Deal deal = dealOptional.get();
        AfricinvestEntitySummary entitySummary = entitySummaryOptional.get();
        DynamicLink dynamicLink =
            new DynamicLink(
                "DEALSOURCE",
                deal,
                entitySummary,
                LinkTypeScopeEnum.STAKEHOLDER.getLabelKey(),
                LinkTypeEnum.DEAL_SOURCE.getLabelKey(),
                deal.getDealName(),
                AfricinvestEntityEnumType.DEAL);

        dynamicLinkRepo.save(dynamicLink);
      }
    }
    DealSource dealSource = this.saveDealSource(dealSourceDto);
    if (dealSourceDto.getId() == null) {
      Deal deal = dealRepository.findById(dealId).get();
      deal.getDealSources().add(dealSource);
      dealRepository.save(deal);
    }
    DealSourceDto result = dealSourceMapper.dealSourceToDealSourceDto(dealSource);
    result.getSource().setName(dealSourceDto.getSource().getName());
    return result;
  }

  @Override
  @Transactional
  public void saveDealSources(Deal deal, Set<DealSourceDto> dealSourceDtos) {
    deal.getDealSources().clear();
    if (dealSourceDtos != null) {
      dealSourceDtos.forEach(
          dealSourceDto -> {
            DealSource dealSource = this.saveDealSource(dealSourceDto);
            deal.getDealSources().add(dealSource);
          });
    }
  }

  private DealSource saveDealSource(DealSourceDto dealSourceDto) {
    DealSource dealSource = dealSourceMapper.dealSourceDtoToDealSource(dealSourceDto);
    return dealSourceRepository.save(dealSource);
  }

  @Override
  public void deleteDealSource(Long dealSourceId, Long dealId) {
    Optional<DealSource> dealSourceOptional = dealSourceRepository.findById(dealSourceId);
    if (dealSourceOptional.isPresent()) {
      DealSource dealSource = dealSourceOptional.get();
      DynamicLink savedDynamicLink =
          dynamicLinkRepo.findByEntitySummary_IdAndDeal_IdAndLinkTypeAndTypeIdentifier(
              dealSource.getSource().getId(),
              dealId,
              LinkTypeScopeEnum.STAKEHOLDER.getLabelKey(),
              "DEALSOURCE");
      if (savedDynamicLink != null) {
        dynamicLinkRepo.deleteById(savedDynamicLink.getId());
      }
    }
    dealSourceRepository.deleteById(dealSourceId);
  }
}
