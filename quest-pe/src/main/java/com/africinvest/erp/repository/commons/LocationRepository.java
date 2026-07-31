package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.Location;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface LocationRepository extends CrudRepository<Location, Long>,
    RevisionRepository<Location, Long, Integer> {

  public List<Location> findByGenericName(String genericName);

  // Case-insensitive helpers for free-text AI matching
  List<Location> findByGenericNameIgnoreCase(String genericName);

  List<Location> findByGenericNameContainingIgnoreCase(String genericName);

  @Modifying
  @NativeQuery("delete from CONTACT_COUNTRIES where CONTACT_ID = ?1")
  public void deleteContactLocation(Long contactId);
}
