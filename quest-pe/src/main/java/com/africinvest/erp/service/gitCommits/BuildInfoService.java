package com.africinvest.erp.service.gitCommits;

import com.africinvest.erp.dto.gitCommits.BuildInfoDto;

import java.util.List;

public interface BuildInfoService {

    List<BuildInfoDto> getBuildInfos();


    List<String> findTags();

    BuildInfoDto save(BuildInfoDto buildInfoDto);

    void mergeBuildWithRecentOne(Long id);
}
