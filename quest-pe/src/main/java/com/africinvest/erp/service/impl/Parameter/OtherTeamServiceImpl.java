package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.OtherTeamMapper;
import com.africinvest.erp.domain.userManagement.OtherTeam;
import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.repository.impactData.AccidentIndicatorRepository;
import com.africinvest.erp.repository.userManagement.OtherTeamRepository;
import com.africinvest.erp.service.Parameter.IOtherTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OtherTeamServiceImpl implements IOtherTeamService {


  final AccidentIndicatorRepository accidentIndicatorRepository;

  private final OtherTeamRepository otherTeamRepository;

  private final OtherTeamMapper otherTeamMapper;


  @Override
  public List<OtherTeamDto> getTeams() {
    List<OtherTeam> otherTeams = otherTeamRepository.findAll();
    List<OtherTeamDto> otherTeamDtos = new ArrayList<>();
    for (OtherTeam team : otherTeams) {
      otherTeamDtos.add(otherTeamMapper.otherTeamToOtherTeamDto(team));
    }
    return otherTeamDtos;
  }

  @Override
  public Boolean validateOtherTeamEmail(String email) {
    List<OtherTeam> otherTeams = otherTeamRepository.findOtherTeamByEmail(email);
    return !otherTeams.isEmpty();
  }

  @Override

  public OtherTeamDto saveTeam(OtherTeamDto team) {
    OtherTeam otherTeam = otherTeamMapper.otherTeamDtoToOtherTeam(team);
    otherTeam = otherTeamRepository.save(otherTeam);
    return otherTeamMapper.otherTeamToOtherTeamDto(otherTeam);
  }

  @Override
  public void deleteTeam(Long id) {
    otherTeamRepository.deleteById(id);
  }
}
