package com.africinvest.erp.agentic.model.investor;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class FollowUpModelDTO {
    private String name;
    private String description;
    private String  dueDate;
    private String status;
    private Set<String> relatedToNames;
    private Set<String> responsibleNames;

}
