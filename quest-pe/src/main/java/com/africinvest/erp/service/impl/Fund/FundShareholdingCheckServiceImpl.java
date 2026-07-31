package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.dto.configuration.ConflictedJointEntityDto;
import com.africinvest.erp.repository.commons.EntityJointsValidation;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.service.Fund.IFundShareholdingCheckService;
import com.africinvest.utils.EntityJointsValidationResult;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FundShareholdingCheckServiceImpl implements IFundShareholdingCheckService {

  private final EntityJointsValidation entityJointsValidation;
  private final FundShareholdingRepository fundShareholdingRepository;

  @Override
  public EntityJointsValidationResult checkFundShareholdingEntityJoints(Long fundShareholdingId) {
    FundShareholding fundShareholding = fundShareholdingRepository.findById(fundShareholdingId).get();
    long entityJointsCount = 0;
    EntityJointsValidationResult result = entityJointsValidation.checkEntityJoints(FundShareholding.class,
        fundShareholding.getInvestor().getId());
    for (ConflictedJointEntityDto entityJoints : result.getConflictedJointsEntites()) {
      if (entityJoints.getCategory().equals("Loan")) {
        entityJointsCount += entityJoints.getRelatedEntities().size();
      } else {
        entityJoints.setRelatedEntities(entityJoints.getRelatedEntities().stream()
                .filter(entity -> Objects.equals(entity.getId(), fundShareholding.getFund().getId())).toList());
        entityJointsCount += entityJoints.getRelatedEntities().size();
      }
    }
    List<ConflictedJointEntityDto>  conflictedJointEntityDtoListFiltered = result.getConflictedJointsEntites().stream()
            .filter(obj -> !obj.getRelatedEntities().isEmpty())
            .collect(Collectors.toList());
    result.setConflictedJointsEntites(conflictedJointEntityDtoListFiltered);
    result.setDeletable(entityJointsCount == 0);
    return result;
  }

}
