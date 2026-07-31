package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.MeetingCategory;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface MeetingCategoryRepository extends CrudRepository<MeetingCategory, Long>,
    RevisionRepository<MeetingCategory, Long, Integer> {

  // public List<MeetingCategory> findByActiveTrue();

  public List<MeetingCategory> findByActiveTrueOrderBySortRankAsc();

  @Modifying
  @Query("update MeetingCategory category set category.active = false where category.id  in ?1")
  public void setActiveFalse(Long id);

}
