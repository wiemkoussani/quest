package com.africinvest.erp.converters.mappers.grantmanagement;


import com.africinvest.erp.converters.mappers.DelegationMapper;
import com.africinvest.erp.converters.mappers.OtherGovernorateMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.dto.grantmanagement.ProjectDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, GrantCompanyMapper.class, PromoterMapper.class, OtherGovernorateMapper.class, DelegationMapper.class})
public interface ProjectMapper {

  public Project projectDtotoProject(ProjectDto projectDto);

  public ProjectDto projecttoProjectDto(Project project);

  public List<ProjectDto> projectListtoProjectDtoList(List<Project> projects);

}
