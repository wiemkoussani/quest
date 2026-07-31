import { Injectable } from '@angular/core';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorWindowComponent, TableDirective, X_SMALL } from 'utils-lib';
import { defer } from 'rxjs';
import { map, mergeMap } from 'rxjs/operators';
import { INTRO_CONFIG_ADMINISTRATION, WindowConfigService, WindowService } from 'window-lib';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { ComponentIdentifierForVisibilityEnum, HeaderConfig, TableVisibilityPropertiesDto } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnVisibilityModifier {
  constructor(
    private windowService: WindowService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowConfigService: WindowConfigService,
  ) {}

  openTableColumnEditor(tableDirective: TableDirective, tableType: ComponentIdentifierForVisibilityEnum) {
    let windowConf = { ...X_SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.columnConfiguration;
    let data = {
      tableColumns: tableDirective.tableColumns,
      tableType,
      tableDirective,
    };
    return defer(() =>
      this.windowService.openWindow(
        TableColumnEditorWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Column Editor'),
        null,
        false,
      ),
    ).pipe(
      mergeMap((tableColumnEditorWindowComponent) => {
        return tableColumnEditorWindowComponent.onDataChange.pipe(
          mergeMap((tableColumn) => {
            return this.tableColumnEditorBackendService
              .updateTemplate(tableColumn, tableType, tableDirective?.visibilityConfig?.id)
              .pipe(map((result: TableColumn) => tableColumn));
          }),
        );
      }),
      map((tableColumn) => {
        tableDirective.tableColumns.find((tableColum) => tableColum.template === tableColumn.template).invisible =
          tableColumn.invisible;
        return tableDirective.tableColumns;
      }),
    );
  }
  openTableColumnEditorWithHeaders(
    tableDirective: TableDirective,
    tableType: ComponentIdentifierForVisibilityEnum,
    headerConfigs: HeaderConfig[],
  ) {
    let data = {
      tableColumns: tableDirective.tableColumns,
      tableType,
      tableDirective,
      headerConfigs,
    };
    let windowConf = { ...X_SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.columnConfiguration;
    return defer(() =>
      this.windowService.openWindow(
        TableColumnEditorWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Column Editor'),
        null,
        false,
      ),
    ).pipe(
      mergeMap((tableColumnEditorWindowComponent) => {
        return tableColumnEditorWindowComponent.onDataChange.pipe(
          mergeMap((tableColumn) => {
            return this.tableColumnEditorBackendService
              .updateTemplate(tableColumn, tableType, tableDirective?.visibilityConfig?.id)
              .pipe(map((result: TableColumn) => tableColumn));
          }),
        );
      }),
      map((tableColumn) => {
        tableDirective.tableColumns.find((tableColum) => tableColum.template === tableColumn.template).invisible =
          tableColumn.invisible;
        return tableDirective.tableColumns;
      }),
    );
  }

  applyVisibilityConfig(tableDirective: TableDirective, visibilityConfig: TableVisibilityPropertiesDto) {
    tableDirective.visibilityConfig = visibilityConfig;
    this.tableColumnEditorBackendService.applyTableVisibilityPropertiesDto(
      visibilityConfig,
      tableDirective.tableColumns,
    );
  }
  resetVisibilityConfig(tableDirective: TableDirective) {
    tableDirective.visibilityConfig = null;
    tableDirective.reloadColumns();
  }
}
