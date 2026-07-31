package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long>,
        RevisionRepository<Address, Long, Integer>, GenericDeleteRepository<Address, Long> {

  List<Address> findAllByContactId(Long id);

  List<Address> findAllByInvestorId(Long id);

  @Query("select distinct company.fullAddress from Company as company where company.id=?1")
  Address findByCompanyId(Long id);


}
