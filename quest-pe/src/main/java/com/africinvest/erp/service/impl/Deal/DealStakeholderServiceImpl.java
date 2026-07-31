package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.DealStakeholderMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.service.Deal.IDealStakeholderService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealStakeholderServiceImpl implements IDealStakeholderService {

  private final DealRepository dealRepository;
  private final StakeholderRepository stakeholderRepository;
  private final DealStakeholderMapper dealStakeholderMapper;


  public StakeholderDto saveDealStakeholder(Long dealId, StakeholderDto stakeholderDto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    Stakeholder stakeholder = dealStakeholderMapper.stakeholderDtoToDealStakeholder(stakeholderDto);
    stakeholder.setDeal(deal);
    stakeholder = stakeholderRepository.save(stakeholder);
    List<Stakeholder> stakeholders = new ArrayList<>();
    if (deal.getStakeholders() == null) {
      stakeholders.add(stakeholder);
      deal.setStakeholders(stakeholders);
    } else {
      deal.getStakeholders().add(stakeholder);
    }
    deal = dealRepository.save(deal);

    return dealStakeholderMapper.stakeholderToDealStakeholderDto(stakeholder);
  }

  public void deleteDealStakeholder(Long stakeholderId, Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);

    List<Stakeholder> stakeholders = deal.getStakeholders().stream()
        .filter(s -> s.getId() != stakeholderId)
        .collect(Collectors.toList());
    deal.setStakeholders(stakeholders);
    dealRepository.save(deal);
    stakeholderRepository.deleteById(stakeholderId);

  }
}
