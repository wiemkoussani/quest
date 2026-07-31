package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.EdmCategory;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface EdmCategoryRepository extends CrudRepository<EdmCategory, Long>,
    RevisionRepository<EdmCategory, Long, Integer> {

  @Query("select folder from EdmCategory as folder where folder.parentFolder is null AND folder.active = true order by folder.sortRank ASC ")
  public List<EdmCategory> findRoots();


  @Modifying
  @Query("update EdmCategory folder set folder.active = false where folder.id  in ?1")
  public void setActiveFalse(Long id);

}
