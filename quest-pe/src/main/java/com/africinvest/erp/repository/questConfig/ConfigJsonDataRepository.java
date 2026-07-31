package com.africinvest.erp.repository.questConfig;

import com.africinvest.erp.domain.questConfig.ConfigJsonData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigJsonDataRepository extends JpaRepository<ConfigJsonData, Long> {

  ConfigJsonData findByUrl(String url);

  @Query("SELECT c.rev FROM ConfigJsonData c WHERE c.url = :url")
  String findRevByUrl(@Param("url") String url);
}
