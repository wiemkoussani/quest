package com.africinvest.erp.agentic.model.presenceForm;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class PresenceFormModelDTO {

    private String nonPermanentMember;

    private String privateEquityTitle;

    private List<PresenceFormTopicModelDTO> topics;
}
