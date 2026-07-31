package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.ActionPlanCategoryParameter;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionPlanCategoryParameterRepository
    extends JpaRepository<ActionPlanCategoryParameter, Long> {

  public List<ActionPlanCategoryParameter> findByActiveTrueOrderBySortRankAsc();

  public List<ActionPlanCategoryParameter> findByActionPlanCategoryEnum(ActionPlanCategoryEnum e);


}
