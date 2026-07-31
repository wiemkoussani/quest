package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.ProjectDto;
import com.africinvest.erp.dto.grantmanagement.ProjectFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IProjectService {

  List<ProjectDto> getProjects();

  List<ProjectDto> getProjectsByPromoter(Long id);

  ResultListWrapper<ProjectDto> getProjectsPage(ProjectFilterDto filter, PageRequest pageRequest,
                                                SpecificationConfig specificationConfig);

  ResultListWrapper<ProjectDto> getProjectsPageByPromoter(ProjectFilterDto filter, PageRequest pageRequest,
                                                          SpecificationConfig specificationConfig, Long promoterId);
}
