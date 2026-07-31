package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GovernanceViewDto {

  private List<CommitteeMembershipDto> auditCommitteeMembers;

  private List<CommitteeMembershipDto> boardOfDirectors;

  private List<CommitteeMembershipDto> remunerationCommitteeMembers;

  private List<CommitteeMembershipDto> strategicCommitteeMembers;

  private List<CommitteeMemberDto> committeeMemberDtos;

  @Deprecated
  private AfricinvestEntityDto auditors;

  private Set<AfricinvestEntityDto> auditorsList;

  public GovernanceViewDto() {
    this.auditCommitteeMembers = new ArrayList<>();
    this.boardOfDirectors = new ArrayList<>();
    this.remunerationCommitteeMembers = new ArrayList<>();
    this.strategicCommitteeMembers = new ArrayList<>();
    this.committeeMemberDtos = new ArrayList<>();
    this.auditorsList = new HashSet<>();
  }
}
