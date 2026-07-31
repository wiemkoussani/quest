package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.KeyFigures;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface KeyFiguresRepository extends GenericDeleteRepository<KeyFigures, Long>,
    RevisionRepository<KeyFigures, Long, Integer> {

}
