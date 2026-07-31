package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.OtherDealParameter;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtherDealParameterRepository extends GenericDeleteRepository<OtherDealParameter, Long>,
        RevisionRepository<OtherDealParameter, Long, Integer> {


    void deleteByDeal_Id(Long id);
}
