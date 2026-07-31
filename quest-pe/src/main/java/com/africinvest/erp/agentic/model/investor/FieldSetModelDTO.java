package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter@Setter

public class FieldSetModelDTO {
    private String fieldsetName;
    private List<FieldModelDTO> fields;
}
