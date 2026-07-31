import { TableVisibilityPropertiesDto, TableColumn, TemplateDto } from 'models-lib';
import { Observable } from 'rxjs';

export interface TableColumnEditorBackendServiceInterface {
  updateTemplate(tablecolumn: TableColumn, tableType: string);
  initialiseTableColumnTemplate(tableType: string, tableColumns: TableColumn[]);
  getTableColumnTemplateInitializer(tableType: string, tableColumns: TableColumn[]);
  initAllTableColumns(dynamicTablePropertiesList: TableVisibilityPropertiesDto[]);
  getTableColumnsDynamically(tableType: string, tableColumns: TableColumn[]);
  getTableColumnsDynamically_(tableType: string, tableColumns: TableColumn[]);
  findTemplateInTableColumns(templateDto: TemplateDto, tableColumns: TableColumn[]);
  updateTableColumnVisibility: (tableColumn: TableColumn, templateDto: TemplateDto) => any;
  getTableVisibilityDetails(tableType: string): Observable<any>;
  deleteTableVisibilityDetails(id: number): Observable<any>;
  saveTableVisibilityDetails(tableVisibilityPropertiesDto: TableVisibilityPropertiesDto): Observable<any>;
  updateTableVisibilityDetails(tableVisibilityPropertiesDto: TableVisibilityPropertiesDto): Observable<any>;
  applyTableVisibilityPropertiesDto(
    tableVisibilityPropertiesDto: TableVisibilityPropertiesDto | any,
    tableColumns: TableColumn[],
  );
}
