package com.africinvest.erp.agentic.model.document;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter
@Setter

public class DocumentModelDTO {
    private String name;
    private String description;
    private List<String> relatedTo;
    private String summary;
    private Integer year;
    private Date docDate;
    private Date uploadDate;
    private List<String> categories;
    private String documentSource;
}
