package com.africinvest.erp.dto.crm;

import com.africinvest.erp.agentic.model.contact.ContactNameModelDTO;
import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ContactAgentFilterDTO {
    private List<ContactNameModelDTO> fullNames;
    private String mainMail;
    private String mainPhone;

    private List<String> tags;

    private List<String> jobTitles;
    private List<String> officesInCharge;

    private List<String> countries;

    private List<String> employerShortcuts;
    private List<String> contactOwnerShortcuts;
    private List<ParameterNameValueModelDTO> types;

    private List<DynamicCategoryDto> categories;

}
