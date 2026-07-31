package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.Tag;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends CrudRepository<Tag, Long>,
    RevisionRepository<Tag, Long, Integer> {

  @Query("select distinct tag from Tag as tag where value LIKE %?1%")
  public List<Tag> findByWordSearch(String word);
}
