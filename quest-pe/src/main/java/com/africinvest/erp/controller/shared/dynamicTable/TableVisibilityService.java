package com.africinvest.erp.controller.shared.dynamicTable;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DynamicTablePropertiesMapper;
import com.africinvest.erp.converters.mappers.TableColumnMapper;
import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.dto.shared.dynamicTable.TableColumnDto;
import com.africinvest.erp.dto.shared.dynamicTable.TableVisibilityDetailsDto;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shared.dynamicTable.TableColumnRepository;
import com.africinvest.erp.service.impl.shared.dynamicTable.ITableVisibilityService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TableVisibilityService implements ITableVisibilityService {

  private final DynamicTableColumnRepository dynamicTableColumnRepository;
  private final TableColumnRepository tableColumnRepository;
  private final TableColumnMapper tableColumnMapper;
  private final DynamicTablePropertiesMapper dynamicTablePropertiesMapper;
  private final SessionBean sessionBean;

  @Override
  public TableColumnDto updateVisibilityForOneColumn(
      TableColumn tableColumn, ComponentIdentifierForVisibilityEnum componentIdentifierForVisibility, Long configId) {
    DynamicTableDetails dynamicTableProperties;
    if (configId >= 0) {
      dynamicTableProperties = dynamicTableColumnRepository.findById(configId).orElse(null);
    } else {
      dynamicTableProperties =
          this.dynamicTableColumnRepository.findByDynamicTableEnumAndUserAndMainConfigTrue(
              componentIdentifierForVisibility,
              sessionBean.getUser());
    }
    TableColumn tableColumnSaved =
        dynamicTableProperties.getTableColumns().stream()
            .filter(tableCol -> tableCol.getTemplate().equals(tableColumn.getTemplate()))
            .toList()
            .get(0);
    tableColumnSaved.setInvisible(tableColumn.isInvisible());
    return tableColumnMapper.tableColumnToTableColumnDto(
        this.tableColumnRepository.save(tableColumnSaved));
  }

  @Override
  public void initVisibilityForTableColumns(TableVisibilityDetailsDto tableVisibilityDetailsDto) {
    DynamicTableDetails savedDynamicTableProperties =
        this.getSavedDynamicTableProperties(
            this.dynamicTablePropertiesMapper.DynamicTableColumnPropertiesDtoToDynamicTableDetails(
                    tableVisibilityDetailsDto));

    boolean isDynamicTablePropertiesExistIntoDatabase =
        this.isDynamicTablePropertiesExistIntoDatabase(savedDynamicTableProperties);

    if (isDynamicTablePropertiesExistIntoDatabase) {
      updateDynamicTableDetails(tableVisibilityDetailsDto, savedDynamicTableProperties,
          tableVisibilityDetailsDto.getDynamicTableEnum() == ComponentIdentifierForVisibilityEnum.CASHFLOW);

    } else {
      DynamicTableDetails dynamicTableDetails = new DynamicTableDetails();
      List<TableColumn> lists =
          this.tableColumnRepository.saveAll(tableVisibilityDetailsDto.getTableColumns());
      dynamicTableDetails.setDynamicTableEnum(tableVisibilityDetailsDto.getDynamicTableEnum());
      dynamicTableDetails.setTableColumns(lists);
      dynamicTableDetails.setUser(sessionBean.getUser());
      this.dynamicTableColumnRepository.save(dynamicTableDetails);
    }

    dynamicTableColumnRepository.findByDynamicTableEnumAndUserAndMainConfigFalse(
        tableVisibilityDetailsDto.getDynamicTableEnum(), sessionBean.getUser()).forEach(
        dynamicTableColumn -> updateDynamicTableDetails(tableVisibilityDetailsDto, dynamicTableColumn, true)
    );

  }

  public void updateDynamicTableDetails(TableVisibilityDetailsDto tableVisibilityDetailsDto, DynamicTableDetails dynamicTableDetails,
                                        boolean invisible) {
    List<String> savedTemplateList = extractSavedTemplates(dynamicTableDetails);

    List<String> listToSave =
        tableVisibilityDetailsDto.getTableColumns().stream()
            .map(elem -> elem.getTemplate())
            .filter(element -> !savedTemplateList.contains(element))
            .toList();

    List<TableColumn> colToSave = listToSave.stream().map(elem -> new TableColumn(elem)).toList();
    colToSave.forEach(tableColumn -> tableColumn.setInvisible(invisible));

    List<TableColumn> tableCols = tableColumnRepository.saveAll(colToSave);
    dynamicTableDetails.getTableColumns().addAll(tableCols);
    dynamicTableColumnRepository.save(dynamicTableDetails);
  }

  @Override
  public void initVisibilityForTableColumnsList(
      TableVisibilityDetailsDto[] tableVisibilityDetailsDtos) {

    for (TableVisibilityDetailsDto dynamicTablePropertiesElem : tableVisibilityDetailsDtos) {
      this.initVisibilityForTableColumns(dynamicTablePropertiesElem);
    }
  }

  @Override
  public ResponseEntity<TableVisibilityDetailsDto> getTableColumnVisibility(
          ComponentIdentifierForVisibilityEnum componentIdentifierForVisibility) {
    return new ResponseEntity<>(
        dynamicTablePropertiesMapper.DynamicTablePropertiesToDynamicTableColumnPropertiesDto(
            dynamicTableColumnRepository.findByDynamicTableEnumAndUserAndMainConfigTrue(
                componentIdentifierForVisibility,
                sessionBean.getUser())),
        HttpStatus.OK);
  }

  @Override
  public void saveTableVisibilityDetailsDto(TableVisibilityDetailsDto tableVisibilityDetailsDto) {
    DynamicTableDetails dynamicTableDetails = new DynamicTableDetails();
    if (!tableVisibilityDetailsDto.isMainConfig()) {
      DynamicTableDetails savedDynamicTableDetails = dynamicTableColumnRepository.findByDynamicTableEnumAndUserAndLabelAndMainConfigFalse(
          tableVisibilityDetailsDto.getDynamicTableEnum(), sessionBean.getUser(), tableVisibilityDetailsDto.getLabel());
      if (savedDynamicTableDetails != null) {
        dynamicTableDetails = savedDynamicTableDetails;
      }
    }
    tableColumnRepository.deleteAll(dynamicTableDetails.getTableColumns());
    if (tableVisibilityDetailsDto.getTableColumns() != null) {
      tableVisibilityDetailsDto.getTableColumns().forEach(tableColumn -> tableColumn.setId(null));
    }
    List<TableColumn> lists =
        this.tableColumnRepository.saveAll(tableVisibilityDetailsDto.getTableColumns());
    dynamicTableDetails.setDynamicTableEnum(tableVisibilityDetailsDto.getDynamicTableEnum());
    dynamicTableDetails.setTableColumns(lists);
    dynamicTableDetails.setUser(sessionBean.getUser());
    dynamicTableDetails.setLabel(tableVisibilityDetailsDto.getLabel());
    dynamicTableDetails.setMainConfig(tableVisibilityDetailsDto.isMainConfig());
    this.dynamicTableColumnRepository.save(dynamicTableDetails);
  }

  @Override
  public void deleteTableVisibilityDetailsDto(Long id) {
    DynamicTableDetails dynamicTableDetails = dynamicTableColumnRepository.findById(id).orElse(null);
    tableColumnRepository.deleteAll(dynamicTableDetails.getTableColumns());
    dynamicTableColumnRepository.delete(dynamicTableDetails);
  }

  @Override
  public List<TableVisibilityDetailsDto> getAllTableVisibilityDetailsDto(ComponentIdentifierForVisibilityEnum componentIdentifierForVisibilityEnum) {
    return dynamicTableColumnRepository.findByDynamicTableEnumAndUserAndMainConfigFalse(
                    componentIdentifierForVisibilityEnum,
            sessionBean.getUser()).stream().map(dynamicTablePropertiesMapper::DynamicTablePropertiesToDynamicTableColumnPropertiesDto)
        .collect(Collectors.toList());
  }

  @Override
  public void updateTableVisibilityDetailsDto(TableVisibilityDetailsDto dynamicTableProperties) {
    DynamicTableDetails dynamicTableDetails = dynamicTableColumnRepository.findById(dynamicTableProperties.getId()).orElse(null);
    dynamicTableDetails.setLabel(dynamicTableProperties.getLabel());
    dynamicTableColumnRepository.save(dynamicTableDetails);
  }

  private boolean isDynamicTablePropertiesExistIntoDatabase(
      DynamicTableDetails dynamicTableDetails) {
    if (dynamicTableDetails != null) {
      return true;
    }
    return false;
  }

  private DynamicTableDetails getSavedDynamicTableProperties(
      DynamicTableDetails dynamicTableDetails) {
    return dynamicTableColumnRepository.findByDynamicTableEnumAndUserAndMainConfigTrue(
        dynamicTableDetails.getDynamicTableEnum(), sessionBean.getUser());
  }

  private List<String> extractSavedTemplates(DynamicTableDetails dynamicTableDetails) {
    return dynamicTableDetails.getTableColumns().stream()
        .map(tableColumn -> tableColumn.getTemplate())
        .toList();
  }
}
