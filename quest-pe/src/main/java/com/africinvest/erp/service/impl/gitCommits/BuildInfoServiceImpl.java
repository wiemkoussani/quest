package com.africinvest.erp.service.impl.gitCommits;

import com.africinvest.erp.converters.mappers.BuildInfoMapper;
import com.africinvest.erp.domain.gitCommits.BuildInfo;
import com.africinvest.erp.dto.gitCommits.BuildInfoDto;
import com.africinvest.erp.repository.commits.BuilInfoRepository;
import com.africinvest.erp.service.gitCommits.BuildInfoService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BuildInfoServiceImpl implements BuildInfoService {

  private final BuilInfoRepository buildInfoRepository;

  private final BuildInfoMapper buildInfoMapper;

  private static final Long SPECIFIC_DATE_TIME = 1662620400000L;  //1662620400000L equals to the date: 2022/09/08 08:00

  @Override
  public List<BuildInfoDto> getBuildInfos() {
    return buildInfoRepository
        .findAllByOrderByBuildTime()
        .stream()
        .filter(buildInfo -> buildInfo.getBuildTime().getTime() > SPECIFIC_DATE_TIME)
        .map(buildInfoMapper::buildInfoToBuildInfoDto)
        .toList();
  }

  @Override
  public List<String> findTags() {
    return buildInfoRepository.findTags();
  }

  @Override
  public BuildInfoDto save(BuildInfoDto buildInfoDto) {
    BuildInfo build = buildInfoMapper.buildInfoDtoToBuildInfo(buildInfoDto);
    BuildInfo savedBuild = buildInfoRepository.save(build);
    return buildInfoMapper.buildInfoToBuildInfoDto(savedBuild);
  }

  @Override
  public void mergeBuildWithRecentOne(Long id) {
    BuildInfo build = getBuildById(id);
    if (build != null) {
      BuildInfo directRecentBuild = getDirectRecentBuild(build.getBuildTime());
      mergeTwoBuilds(build, directRecentBuild);

    }
  }

  private void mergeTwoBuilds(BuildInfo build, BuildInfo directRecentBuild) {
    directRecentBuild.getCommits().addAll(build.getCommits());
    buildInfoRepository.save(directRecentBuild);
    buildInfoRepository.delete(build);
  }

  private BuildInfo getDirectRecentBuild(Date buildTime) {
    return buildInfoRepository.findMostRecentBuild(buildTime);
  }

  private BuildInfo getBuildById(Long id) {
    return buildInfoRepository.findById(id).orElse(null);
  }

}
