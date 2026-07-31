package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.MetricSection;
import com.africinvest.erp.enumerations.MetricSectionTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface MetricSectionRepository extends CrudRepository<MetricSection, Long>,
    RevisionRepository<MetricSection, Long, Integer> {

  public List<MetricSection> findByActiveTrueAndType(MetricSectionTypeEnum type);

  @Query("select distinct metrics from MetricSection as metrics left join metrics.subSections msSub left join msSub.metrics msSubM where metrics.active=true and metrics.type=?1 and ((lower(metrics.name) LIKE lower(CONCAT('%',?2,'%'))) or (lower(msSub.name) LIKE lower(CONCAT('%',?2,'%')))or ((lower(msSubM.name) LIKE lower(CONCAT('%',?2,'%'))) and msSubM.active=true))")
  public List<MetricSection> findByActiveTrueAndTypeAndNameIsContaining(MetricSectionTypeEnum type,
      String filterWord);

  @Modifying
  @Query("update MetricSection m set m.active=false where m.id in ?1")
  void deleteMetricSections(List<Long> ids);

}
