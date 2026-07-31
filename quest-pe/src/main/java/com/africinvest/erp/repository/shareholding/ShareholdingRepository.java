package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.dto.shareholding.ShareholdingDto;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;

@Repository
public interface ShareholdingRepository extends GenericDeleteRepository<Shareholding, Long>,
    RevisionRepository<Shareholding, Long, Integer> {

  List<Shareholding> findByCompanyIdAndDateLessThanEqual(Long companyId, Date date);

  Shareholding findFirstByCompanyIdAndShareholderIdAndDateLessThanEqualOrderByDateDesc(
      Long companyId,
      Long shareholderId, Date date);


  @Query("select new com.africinvest.erp.dto.shareholding.ShareholdingDto(sh.company.id, sh.shareholder.id,sh) from Shareholding sh where sh.date <= ?1 order by date desc")
  List<ShareholdingDto> findShareholdingByDateLessThanEqualOrderByDateDesc(Date date);

  @Modifying
  @Query("delete  from Shareholding  where shareholder.id in  ?1")
  public void deleteAllByShareholderIdIn(List<Long> shareholderId);

  void deleteByCompany_Id(Long id);


}
