package com.africinvest.erp.agentic.model.signature;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class SignatureModelDTO {

    private String permanentMember;
    private String title;
    private String executiveCommitteeTitle;
    private String comments;
    private List<DealSignatureAndApprovalModelDTO> dealSignatureAndApprovals;



}
