import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { map } from 'rxjs/operators';
import { TableColumn } from '../../utils/models/table-column';
import { ComponentIdentifierForVisibilityEnum, TableVisibilityPropertiesDto, TemplateDto } from 'models-lib';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class TableColumnEditorBackendService extends BaseHttpService {
  private uri = `${this.baseResourceURI}/dynamic-table`;

  constructor(private http: HttpClient) {
    super('');
  }

  updateTemplate(tablecolumn: TableColumn, tableType: ComponentIdentifierForVisibilityEnum, configId: number = -1) {
    let templateDto: TemplateDto = {
      template: tablecolumn.template,
      invisible: tablecolumn.invisible,
    };
    if (configId == null) {
      configId = -1;
    }
    return this.http.put(this.uri, templateDto, { params: { qTableType: tableType, configId } });
  }

  public initialiseTableColumnTemplate(tableType: string, tableColumns: TableColumn[]) {
    let templateDtoListToSave: TemplateDto[] = tableColumns.map((tableColumn) => {
      return { template: tableColumn.template } as TemplateDto;
    });
    let dynamicTableProperties: TableVisibilityPropertiesDto = {
      dynamicTableEnum: tableType,
      tableColumns: templateDtoListToSave,
    };
    this.http.post(this.uri, dynamicTableProperties).subscribe();
  }

  public getTableColumnTemplateInitializer(tableType: string, tableColumns: TableColumn[]) {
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
        map((dynamicTableProperties) => this.applyTableVisibilityPropertiesDto(dynamicTableProperties, tableColumns)),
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

  public applyTableVisibilityPropertiesDto(
    tableVisibilityPropertiesDto: TableVisibilityPropertiesDto | any,
    tableColumns: TableColumn[],
  ) {
    tableVisibilityPropertiesDto.tableColumns.forEach((templateDto) => {
      let currentTableColumn = this.findTemplateInTableColumns(templateDto, tableColumns);
      if (currentTableColumn != null) {
        this.updateTableColumnVisibility(currentTableColumn, templateDto);
      }
    });
  }

  private findTemplateInTableColumns(templateDto: TemplateDto, tableColumns: TableColumn[]) {
    return tableColumns.find((tablecolumn) => {
      return templateDto.template === tablecolumn.template;
    });
  }

  private updateTableColumnVisibility = (tableColumn: TableColumn, templateDto: TemplateDto) => {
    if (tableColumn.clientVisible) {
      tableColumn.invisible = templateDto.invisible;
    }
  };

  public getTableVisibilityDetails(tableType: ComponentIdentifierForVisibilityEnum): Observable<any> {
    let options = { ...this.options };
    let params: any = {};
    params.qTableType = tableType;
    options.params = params;
    options.withCredentials = true;
    return this.http.get(`${this.uri}/table-visibility-details`, options);
  }

  public deleteTableVisibilityDetails(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(`${this.uri}/table-visibility-details/${id}`, options);
  }

  public saveTableVisibilityDetails(tableVisibilityPropertiesDto: TableVisibilityPropertiesDto): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(`${this.uri}/table-visibility-details`, tableVisibilityPropertiesDto, options);
  }
  public updateTableVisibilityDetails(tableVisibilityPropertiesDto: TableVisibilityPropertiesDto): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put(`${this.uri}/table-visibility-details`, tableVisibilityPropertiesDto, options);
  }
}
