package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import java.util.Date;
import java.util.List;

public interface ShareholdingEventRepository extends GenericDeleteRepository<ShareholdingEvent, Long>,
    RevisionRepository<ShareholdingEvent, Long, Integer> {

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company= ?1 and  shareholdingEvent.capTable.name= ?3 and (CAST(shareholdingEvent.date as date) <= CAST(?2 as date)) order by shareholdingEvent.date desc, shareholdingEvent.id desc")
  List<ShareholdingEvent> findLastByCompanyAndGivenDateAndCapTableName(Company company, Date date,
      String captiName, Pageable pageable);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company = ?1 and (CAST(shareholdingEvent.date as date) <= CAST(?2 as date)) and (shareholdingEvent <> ?3) order by shareholdingEvent.date desc, shareholdingEvent.id desc")
  List<ShareholdingEvent> findPreviousEventByCompanyAndEvent(Company company, Date date,
      ShareholdingEvent event);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company= ?1 and (CAST(shareholdingEvent.date as date) >= CAST(?2 as date)) and (shareholdingEvent <> ?3) order by shareholdingEvent.date asc, shareholdingEvent.id asc")
  List<ShareholdingEvent> findPosteriorListByCompanyAndGivenDate(Company company, Date date,
      ShareholdingEvent event);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company.id = ?1 and (CAST(shareholdingEvent.date as date) <= CAST(?2 as date)) order by shareholdingEvent.date desc, shareholdingEvent.id desc")
  List<ShareholdingEvent> findLastByCompanyIdAndGivenDate(Long companyId, Date date,
      Pageable pageable);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company = ?1 and shareholdingEvent.capTable.name=?2 order by (CAST(shareholdingEvent.date as date)) asc, shareholdingEvent.id asc")
  List<ShareholdingEvent> findAllEventsByCompanyAndCaptableName(Company company, String name);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company = ?1  order by (CAST(shareholdingEvent.date as date)) asc, shareholdingEvent.id asc")
  List<ShareholdingEvent> findAllEventsByCompany(Company company);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.capTable.capitalization.company = ?1 and (shareholdingEvent.id > ?2) and (CAST(shareholdingEvent.date as date) >= CAST(?3 as date)) order by shareholdingEvent.date asc, shareholdingEvent.id asc")
  List<ShareholdingEvent> findRightNeighbour(Company company, Long eventId, Date date,
      Pageable pageable);

  /*
   * -----------------------------------------------------------------------------
   * -----------------------------------------------------------------------------
   * -------------------------------------
   */

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.spv = ?1 and (CAST(shareholdingEvent.date as date) <= CAST(?2 as date)) order by shareholdingEvent.date desc, shareholdingEvent.id desc")
  List<ShareholdingEvent> findLastBySPVAndGivenDate(SPV spv, Date date, Pageable pageable);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.spv = ?1 and (CAST(shareholdingEvent.date as date) <= CAST(?2 as date)) and (shareholdingEvent <> ?3) order by shareholdingEvent.date desc, shareholdingEvent.id desc")
  List<ShareholdingEvent> findPreviousEventBySPVAndEvent(SPV spv, Date date,
      ShareholdingEvent event);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.spv = ?1 and (CAST(shareholdingEvent.date as date) >= CAST(?2 as date)) and (shareholdingEvent <> ?3) order by shareholdingEvent.date asc, shareholdingEvent.id asc")
  List<ShareholdingEvent> findPosteriorListBySPVAndGivenDate(SPV spv, Date date,
      ShareholdingEvent event);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.spv.id = ?1 and (CAST(shareholdingEvent.date as date) <= CAST(?2 as date)) order by shareholdingEvent.date desc, shareholdingEvent.id desc")
  List<ShareholdingEvent> findLastBySPVIdAndGivenDate(Long spvId, Date date, Pageable pageable);

  @Query("select shareholdingEvent from ShareholdingEvent as shareholdingEvent where shareholdingEvent.spv = ?1 order by (CAST(shareholdingEvent.date as date)) asc, shareholdingEvent.id asc")
  List<ShareholdingEvent> findAllEventsBySPV(SPV spv);

  void deleteBySpv(SPV spv);

}
