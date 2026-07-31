package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.repository.base.GenericDeleteRepository;

import java.util.List;

public interface MainTermsRepository extends GenericDeleteRepository<MainTerm, Long> {

    List<MainTerm> findByDealId(Long id);
}
