package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.FicheESG;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FicheESGRepository extends CrudRepository<FicheESG, Long>,
    RevisionRepository<FicheESG, Long, Integer> {

  @Modifying
  @NativeQuery("delete from FICHEESG_CONTACTS where CONTACT_ID = ?1")
  public void deleteContact(Long contactId);

  FicheESG findFicheESGByCompany_Id(Long companyId);

  @Query("SELECT f FROM FicheESG f JOIN f.contacts c where c.id = ?1")
  Set<FicheESG> findAllByContactId(Long contactId);

  List<FicheESG> findAll();


}
