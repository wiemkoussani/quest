package com.africinvest.erp.repository.searchHistory;

import com.africinvest.erp.domain.commons.SearchHistory;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
public interface SearchHistoryRepository extends GenericDeleteRepository<SearchHistory, Long> {

  public List<SearchHistory> findByUser_Id(Long userId);

  @Override
  @Modifying
  @NativeQuery("delete from search_history where search_history.id=?1")
  void deleteById(Long aLong);
}
