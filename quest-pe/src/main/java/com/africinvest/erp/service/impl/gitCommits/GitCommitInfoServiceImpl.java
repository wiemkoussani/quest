package com.africinvest.erp.service.impl.gitCommits;

import com.africinvest.erp.converters.mappers.GitCommitInfoMapper;
import com.africinvest.erp.dto.gitCommits.GitCommitInfoDto;
import com.africinvest.erp.repository.commits.GitCommitInfoRepository;
import com.africinvest.erp.service.gitCommits.GitCommitInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GitCommitInfoServiceImpl implements GitCommitInfoService {

  private final GitCommitInfoRepository commitInfoRepository;
  private final GitCommitInfoMapper commitInfoMapper;

  @Override
  public GitCommitInfoDto save(GitCommitInfoDto commitInfoDto) {
    return commitInfoMapper.gitCommitInfoToGitCommitInfoDto(
        commitInfoRepository.save(commitInfoMapper.gitCommitInfoDtoToGitCommitInfo(commitInfoDto)));
  }
}
