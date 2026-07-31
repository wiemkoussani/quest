package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactInsurance;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface ImpactInsuranceRepository
    extends CrudRepository<ImpactInsurance, Long>, ImpactInsuranceRepositoryCustom {

  public List<ImpactInsurance> findAll();

}
