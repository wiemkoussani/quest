package com.africinvest.erp.repository.timesheet;

import com.africinvest.erp.domain.timeSheet.WorkCategory;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkCategoryRepository extends CrudRepository<WorkCategory, Long> {

  @Query("select category from WorkCategory as category where category.parent is null AND category.active = true order by category.sortRank asc ")
  List<WorkCategory> findRoots();

  @Modifying
  @Query("update WorkCategory category set category.active = false where category.id  in ?1")
  public void setActiveFalse(Long id);


}
