package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactBanking;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface ImpactBankingRepository extends CrudRepository<ImpactBanking, Long>,
    ImpactBankingRepositoryCustom {

  public List<ImpactBanking> findAll();

}
