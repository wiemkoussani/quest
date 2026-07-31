package com.africinvest.erp.service.impl.shared.dynamicTable;

import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.dto.shared.dynamicTable.TableColumnDto;
import com.africinvest.erp.dto.shared.dynamicTable.TableVisibilityDetailsDto;
import java.util.List;

import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import org.springframework.http.ResponseEntity;

/**
 * Service interface for managing the visibility of table columns
 * for different components in the application. Provides methods
 * to initialize, update, retrieve, and delete visibility configurations.
 */
public interface ITableVisibilityService {

  /**
   * Updates the visibility of a single table column for a specific component.
   *
   * @param tableColumn                     the table column to update
   * @param componentIdentifierForVisibility the component identifier (enum) for which visibility is updated
   * @param configId                        the ID of the visibility configuration to update
   * @return a DTO representing the updated table column visibility
   */
  TableColumnDto updateVisibilityForOneColumn(
      TableColumn tableColumn, ComponentIdentifierForVisibilityEnum componentIdentifierForVisibility, Long configId);

  /**
   * Initializes visibility settings for table columns based on
   * a provided TableVisibilityDetailsDto object.
   *
   * @param tableVisibilityDetailsDto the DTO containing visibility settings
   */
  void initVisibilityForTableColumns(TableVisibilityDetailsDto tableVisibilityDetailsDto);

  /**
   * Initializes visibility settings for multiple table columns.
   *
   * @param tableVisibilityDetailsDtos array of DTOs containing visibility settings
   */
  void initVisibilityForTableColumnsList(TableVisibilityDetailsDto[] tableVisibilityDetailsDtos);

  /**
   * Retrieves the visibility details for a specific table/component.
   *
   * @param componentIdentifierForVisibility the component identifier (enum)
   * @return a ResponseEntity containing the visibility details DTO
   */
  ResponseEntity<TableVisibilityDetailsDto> getTableColumnVisibility(
          ComponentIdentifierForVisibilityEnum componentIdentifierForVisibility);

  /**
   * Saves a new visibility configuration for a table/component.
   *
   * @param tableVisibilityDetailsDto the DTO containing visibility settings to save
   */
  void saveTableVisibilityDetailsDto(TableVisibilityDetailsDto tableVisibilityDetailsDto);

  /**
   * Deletes a visibility configuration by its ID.
   *
   * @param id the ID of the visibility configuration to delete
   */
  void deleteTableVisibilityDetailsDto(Long id);

  /**
   * Retrieves all visibility configurations for a specific component type.
   *
   * @param componentIdentifierForVisibility the component type (enum)
   * @return a list of visibility configuration DTOs
   */
  List<TableVisibilityDetailsDto> getAllTableVisibilityDetailsDto(ComponentIdentifierForVisibilityEnum componentIdentifierForVisibility);

  /**
   * Updates an existing visibility configuration for a table/component.
   *
   * @param tableVisibilityDetailsDto the DTO containing updated visibility settings
   */
  void updateTableVisibilityDetailsDto(TableVisibilityDetailsDto tableVisibilityDetailsDto);
}
