package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.gitCommits.GitCommitInfo;
import com.africinvest.erp.dto.gitCommits.GitCommitInfoDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)

public interface GitCommitInfoMapper {


  GitCommitInfoDto gitCommitInfoToGitCommitInfoDto(GitCommitInfo gitCommitInfo);


  GitCommitInfo gitCommitInfoDtoToGitCommitInfo(GitCommitInfoDto gitCommitInfoDto);

  List<GitCommitInfoDto> gitCommitInfoListToGitCommitInfoDtoList(
      List<GitCommitInfo> gitCommitInfoList);

  List<GitCommitInfo> gitCommitInfoDtoListToGitCommitInfoList(
      List<GitCommitInfoDto> gitCommitInfoDtoList);
}
