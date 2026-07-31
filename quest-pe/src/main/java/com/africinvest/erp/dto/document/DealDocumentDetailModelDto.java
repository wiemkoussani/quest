package com.africinvest.erp.dto.document;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DealDocumentDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<DocumentDto> documents;
}
