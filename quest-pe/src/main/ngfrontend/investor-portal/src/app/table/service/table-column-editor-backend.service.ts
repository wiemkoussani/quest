import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { HttpClient } from '@angular/common/http';
import { map } from 'rxjs/operators';
import { TableColumn, TableVisibilityPropertiesDto, TemplateDto } from 'models-lib';
import { BaseHttpService } from 'src/app/shared/services/base-http.service';
import { ComponentIdentifierForVisibilityEnum } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnEditorBackendService extends BaseHttpService {
  private uri = `${this.baseResourceURI}/dynamic-table`;

  constructor(private translate: TranslateService, private http: HttpClient) {
    super('');
  }

  updateTemplate(tablecolumn: TableColumn, tableType: ComponentIdentifierForVisibilityEnum) {
    let templateDto: TemplateDto = {
      template: tablecolumn.template,
      invisible: tablecolumn.invisible,
    };
    return this.http.put(this.uri, templateDto, { params: { qTableType: tableType } });
  }

  public initialiseTableColumnTemplate(tableType: ComponentIdentifierForVisibilityEnum, tableColumns: TableColumn[]) {
    let templateDtoListToSave: TemplateDto[] = tableColumns.map((tableColumn) => {
      return { template: tableColumn.template } as TemplateDto;
    });
    let dynamicTableProperties: TableVisibilityPropertiesDto = {
      dynamicTableEnum: tableType,
      tableColumns: templateDtoListToSave,
    };
    this.http.post(this.uri, dynamicTableProperties).subscribe();
  }

  public getTableColumnTemplateInitializer(
    tableType: ComponentIdentifierForVisibilityEnum,
    tableColumns: TableColumn[],
  ) {
    let templateDtoListToSave: TemplateDto[] = tableColumns.map((tableColumn) => {
      return { template: tableColumn.template } as TemplateDto;
    });
    let dynamicTableProperties: TableVisibilityPropertiesDto = {
      dynamicTableEnum: tableType,
      tableColumns: templateDtoListToSave,
    };
    return dynamicTableProperties;
  }

  initAllTableColumns(dynamicTablePropertiesList: TableVisibilityPropertiesDto[]) {
    return this.http.post(`${this.uri}/init-all`, dynamicTablePropertiesList).toPromise();
  }

  public getTableColumnsDynamically(tableType: ComponentIdentifierForVisibilityEnum, tableColumns: TableColumn[]) {
    let httpOptions = { params: { qTableType: tableType } };

    this.http
      .get<TableVisibilityPropertiesDto>(this.uri, httpOptions)
      .pipe(
        map((dynamicTableProperties) =>
          dynamicTableProperties.tableColumns.forEach((templateDto) => {
            let currentTableColumn = this.findTemplateInTableColumns(templateDto, tableColumns);
            if (currentTableColumn != null) {
              this.updateTableColumnVisibility(currentTableColumn, templateDto);
            }
          }),
        ),
      )
      .subscribe();
    return tableColumns;
  }

  public getTableColumnsDynamically_(tableType: ComponentIdentifierForVisibilityEnum, tableColumns: TableColumn[]) {
    let httpOptions = { params: { qTableType: tableType } };

    return this.http.get<TableVisibilityPropertiesDto>(this.uri, httpOptions).pipe(
      map((dynamicTableProperties) =>
        dynamicTableProperties.tableColumns.forEach((templateDto) => {
          let currentTableColumn = this.findTemplateInTableColumns(templateDto, tableColumns);
          if (currentTableColumn != null) {
            this.updateTableColumnVisibility(currentTableColumn, templateDto);
          }
          return currentTableColumn;
        }),
      ),
    );
  }

  private findTemplateInTableColumns(templateDto: TemplateDto, tableColumns: TableColumn[]) {
    return tableColumns.find((tablecolumn) => {
      return templateDto.template === tablecolumn.template;
    });
  }

  private updateTableColumnVisibility = (tableColumn: TableColumn, templateDto: TemplateDto) => {
    tableColumn.invisible = templateDto.invisible;
  };
}
