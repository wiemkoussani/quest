package com.africinvest.erp.service.impl.Mission;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.mission.BudgetMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.mission.Budget;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.BudgetDto;
import com.africinvest.erp.dto.mission.MissionBudgetFilterDto;
import com.africinvest.erp.repository.mission.BudgetRepository;
import com.africinvest.erp.repository.mission.MissionRequestRepository;
import com.africinvest.erp.repository.specification.BudgetSpecification;
import com.africinvest.erp.service.Mission.IBudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements IBudgetService {

  private final BudgetRepository budgetRepository;
  private final MissionRequestRepository missionRequestRepository;
  private final BudgetMapper budgetMapper;


  @Override
  public void deleteBudget(Long id) {
    budgetRepository.deleteById(id);
  }

  @Override
  @Transactional
  public void saveBudget(Long requestId, BudgetDto budgetDto) {
    Optional<MissionRequest> missionRequest = missionRequestRepository.findById(requestId);
    if (missionRequest.isPresent()) {
      Budget savedBudget = budgetRepository.save
          (budgetMapper.budgetDtoToBudget(budgetDto));
      if (budgetDto.getId() == null)
        missionRequest.get().getBudget().add(savedBudget);
    }
  }

  @Override
  public ResultListWrapper<BudgetDto> getBudgetsPage(MissionBudgetFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig) {
    Specification<Budget> specification = Specification.where(
        new EntitySpecification<>(this.getBudgetSpecification(filter), specificationConfig));
    List<Budget> budgets = budgetRepository.findAll(specification, pageRequest).getContent();
    List<BudgetDto> budgetDtos =
        budgets.stream().map(budgetMapper::budgetToBudgetDto).toList();
    Long count = budgetRepository.count(specification);
    return new ResultListWrapper<>(count, budgetDtos);
  }

  private BudgetSpecification getBudgetSpecification(MissionBudgetFilterDto filter) {
    return new BudgetSpecification(new ArrayList<>(filter.getMissionIds()), new ArrayList<>(filter.getMissionRequestIds()));
  }
}
