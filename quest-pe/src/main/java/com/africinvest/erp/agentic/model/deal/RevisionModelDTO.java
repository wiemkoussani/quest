package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.history.RevisionMetadata;

import java.util.Date;
@Getter
@Setter

public class RevisionModelDTO {
    private RevisionMetadata.RevisionType operationType;

    private Date revisionDate;

    private String responsibleName;
}
