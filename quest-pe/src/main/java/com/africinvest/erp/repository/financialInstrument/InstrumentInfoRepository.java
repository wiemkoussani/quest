package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InstrumentInfoRepository extends GenericDeleteRepository<InstrumentInfo, Long>, JpaSpecificationExecutor<InstrumentInfo>,
    RevisionRepository<InstrumentInfo, Long, Integer>, JpaRepository<InstrumentInfo, Long> {

  List<InstrumentInfo> findInstrumentInfoByCompany_Id(Long companyID);
  List<InstrumentInfo> findInstrumentInfoByCompany_IdIn(List<Long> companyIds);

  InstrumentInfo findByNameAndCompany_ShortName(String name, String companyShortName);



  @Query("SELECT i FROM InstrumentInfo i WHERE i.company.id IN :companyIds")
    List<InstrumentInfo> findByCompanyIdIn(@Param("companyIds") List<Long> companyIds);

  void deleteByCompany_Id(Long id);

}
