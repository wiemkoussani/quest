package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.GICS;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface GICSRepository extends CrudRepository<GICS, Long>,
    RevisionRepository<GICS, Long, Integer> {

  List<GICS> findByGenericName(String genericName);

  // Case-insensitive helpers for sector name matching
  List<GICS> findByGenericNameIgnoreCase(String genericName);

  List<GICS> findByGenericNameContainingIgnoreCase(String genericName);

}
