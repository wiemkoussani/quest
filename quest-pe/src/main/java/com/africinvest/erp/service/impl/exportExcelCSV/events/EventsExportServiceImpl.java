package com.africinvest.erp.service.impl.exportExcelCSV.events;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.events.EventsExportDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.service.Fund.IFundRaisingEventsService;
import com.africinvest.erp.service.exportExcelCSV.events.IEventExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventsExportServiceImpl implements IEventExportService {
  private final ICellBuilder<EventDto> cellBuilder;
  private final GenericExportService genericExportService;
  private final IFundRaisingEventsService fundRaisingEventsService;

  @Override
  public DocumentDto exportEvents(
      SpecificationConfig specificationConfig,
      EventsExportDto receivableExportDto,
      String displayEventParam) {

    List<EventDto> events =
        fundRaisingEventsService.getFundRaisingEvents(displayEventParam, specificationConfig);

    return genericExportService.createAndSaveExportDocument(
        receivableExportDto, events, this.cellBuilder, "events.csv");
  }
}
