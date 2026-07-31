package com.africinvest.erp.agentic.model.deal;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamMemberModelDTO {

    private String firstname;
    private String lastname;

    private String label;

    private String type;

    private boolean boardMember;

    private boolean investmentTeamMember;

    private List<String> positions;

    public TeamMemberModelDTO() {
        this.positions = new ArrayList<>();
    }

}