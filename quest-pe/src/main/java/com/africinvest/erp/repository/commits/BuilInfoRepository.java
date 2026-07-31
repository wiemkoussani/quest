package com.africinvest.erp.repository.commits;

import com.africinvest.erp.domain.gitCommits.BuildInfo;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BuilInfoRepository extends JpaRepository<BuildInfo, Long> {

  Optional<BuildInfo> findFirstByOrderByBuildTimeDesc();

  List<BuildInfo> findAllByOrderByBuildTime();

  @Query("select distinct tags from BuildInfo where tags != '' ")
  List<String> findTags();

  @NativeQuery("SELECT * FROM build_info WHERE buildTime > ?1 ORDER BY buildTime ASC limit 1")
  BuildInfo findMostRecentBuild(Date buildTime);


}
