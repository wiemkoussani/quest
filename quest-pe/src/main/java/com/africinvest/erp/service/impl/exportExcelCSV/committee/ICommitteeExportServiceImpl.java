package com.africinvest.erp.service.impl.exportExcelCSV.committee;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.CommitteeMeetingGridDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.committee.CommitteeExportDto;
import com.africinvest.erp.service.committee.ICommitteeExportService;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ICommitteeExportServiceImpl implements ICommitteeExportService {
  private final ICommitteeMeetingService committeeMeetingService;
  private final ICellBuilder<CommitteeMeetingGridDto> cellBuilder;
  private final GenericExportService genericExportService;

  @Override
  public DocumentDto exportCommittee(
      SpecificationConfig specificationConfig, CommitteeExportDto committeeExportDto) {

    List<CommitteeMeetingGridDto> committeeMeetings =
        committeeMeetingService.getAllCommitteeFromSpecification(
            committeeExportDto.getFilterDto(), specificationConfig);

    return genericExportService.createAndSaveExportDocument(
        committeeExportDto, committeeMeetings, this.cellBuilder, "committee.csv");
  }

}
