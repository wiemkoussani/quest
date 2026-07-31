package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactClassic;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ImpactClassicRepository extends CrudRepository<ImpactClassic, Long>,
    ImpactClassicRepositoryCustom, RevisionRepository<ImpactClassic, Long, Integer> {

  public List<ImpactClassic> findAll();

}
