package com.africinvest.erp.repository.commits;

import com.africinvest.erp.domain.gitCommits.GitCommitInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;


@Repository
public interface GitCommitInfoRepository extends JpaRepository<GitCommitInfo, Long> {


  @NativeQuery("SELECT * FROM git_commit_info WHERE id IN (SELECT commits_id FROM build_info__commits WHERE build_info_id = (SELECT Max(build_info_id) FROM build_info__commits)) AND id = (SELECT MIN(id) FROM git_commit_info WHERE commitTime = (SELECT MAX(commitTime) FROM git_commit_info))")
  GitCommitInfo getLastCommit();
}

