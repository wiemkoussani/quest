package com.africinvest.erp.repository.followUp;

import com.africinvest.erp.domain.followUp.FollowUp;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface FollowUpRepository extends JpaRepository<FollowUp, Long>, JpaSpecificationExecutor<FollowUp>,
    RevisionRepository<FollowUp, Long, Integer> {

  @Query("select followUp.id from FollowUp followUp where followUp.activity.id =?1")
  List<Long> findByActivity_Id(Long id);

  void deleteByIdIn(Collection<Long> ids);


  @Query("select f from FollowUp f inner join f.relatedTo relatedTo where relatedTo.id = ?1")
  List<FollowUp> findByRelatedToId(Long id);

  @Modifying
  @NativeQuery("delete from follow_up__related_to where relatedTo_id = :summaryId")
  void deleteRelatedToBySummaryId(@Param("summaryId") Long summaryId);


}
