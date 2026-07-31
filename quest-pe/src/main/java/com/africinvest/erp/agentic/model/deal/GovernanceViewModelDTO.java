package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.dto.committee.CommitteeMembershipModelDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class GovernanceViewModelDTO {
    private List<CommitteeMembershipModelDto> boardOfDirectors;
    private List<CommitteeMembershipModelDto> auditCommitteeMembers;
    private List<CommitteeMembershipModelDto> remunerationCommitteeMembers;
    private List<CommitteeMembershipModelDto> strategicCommitteeMembers;
    private List<String> auditors;
}
