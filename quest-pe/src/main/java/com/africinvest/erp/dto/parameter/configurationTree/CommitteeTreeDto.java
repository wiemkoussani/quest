package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CommitteeTreeDto {

  private ArrayList<ParameterDto> committeeMembers;

  private ArrayList<ParameterDto> committeeMeetingType;

  private ArrayList<ParameterDto> executiveCommitteeTitle;

  private ArrayList<ParameterDto> committeeLocations;
}
