import { Component, EventEmitter, Inject, Input, OnDestroy, OnInit, Optional, Output } from '@angular/core';
import { Window } from 'window-lib';
import { map, takeUntil } from 'rxjs/operators';

import { Subject } from 'rxjs';
import { CurrentSubscriptionServiceDestroyer } from './current-subscription-service-destroyer.service';
import { TableColumn, TableVisibilityPropertiesDto, VisibilityConfiguration } from 'models-lib';
import { TableColumnEditorBackendServiceInterface } from '../../interfaces/table-column-editor-backend.service.interface';
import { TableDirective } from '../../directives';

@Component({
  selector: 'app-table-column-editor-window',
  templateUrl: './table-column-editor-window.component.html',
  styleUrls: ['./table-column-editor-window.component.css'],
  providers: [CurrentSubscriptionServiceDestroyer],
})
export class TableColumnEditorWindowComponent extends Window implements OnInit, OnDestroy {
  private toggleCheck = new Subject<TableColumn>();

  private toggleCheck$ = this.toggleCheck.asObservable().pipe(
    takeUntil(this.destroyer.destroySubject),
    map((tableColumn) => {
      tableColumn.invisible = !tableColumn.invisible;
      return tableColumn;
    }),
  );

  @Input() data: { tableColumns: TableColumn[]; tableType: string; tableDirective: TableDirective; headerConfigs: any };
  tableVisibilityPropertiesDtos: TableVisibilityPropertiesDto[];

  tableColumns: TableColumn[] = [];
  configLabel: string = '';
  tableDirective: TableDirective;
  saving = false;
  updating: boolean = false;
  editingConfigId: number = null;

  constructor(
    private destroyer: CurrentSubscriptionServiceDestroyer,
    @Optional()
    @Inject('TableColumnEditorBackendService')
    private tableColumnEditorBackendService: TableColumnEditorBackendServiceInterface,
  ) {
    super();
  }

  ngOnInit(): void {
    this.toggleCheck$.subscribe();
    this.tableColumns = this.data.tableColumns;
    this.tableDirective = this.data.tableDirective;
    this.tableColumns = this.tableColumns.filter((col) => col.styleClass != 'Hidden');
    this.getTableVisibilityDetails();
    this.tableDirective.onTableColumnUpdate.subscribe((tableColumns) => {
      this.tableColumns = tableColumns;
      this.tableColumns = this.tableColumns.filter((col) => col.styleClass != 'Hidden');
    });
  }
  isHeaderVisible(headerConfig: any) {
    return this.tableDirective.tableColumns.some(
      (tableColum) =>
        headerConfig.templates.includes(tableColum.template) && tableColum.clientVisible,
    );
  }
  tableColumnInHeaderTemplates(tableColumn: TableColumn, headerConfig: any) {
    return headerConfig.templates.includes(tableColumn.template);
  }
  getTableVisibilityDetails() {
    this.tableColumnEditorBackendService
      .getTableVisibilityDetails(this.data.tableType)
      .subscribe((res) => (this.tableVisibilityPropertiesDtos = res));
  }

  onToggleTableColumnCheck(tableColumn: TableColumn) {
    if (this?.tableDirective?.visibilityConfig != null) {
      let column = this?.tableDirective?.visibilityConfig.tableColumns.find(
        (column) => column.template == tableColumn.template,
      );
      if (column != null) {
        column.invisible = !column.invisible;
      }
    }
    this.toggleCheck.next(tableColumn);
    this.dataChangeEvent.emit(tableColumn);
  }

  ngOnDestroy(): void {
    this.destroyer.cleanSubscription();
  }
  delete(visibilityConfig: TableVisibilityPropertiesDto) {
    if (this.tableDirective?.visibilityConfig?.id == visibilityConfig?.id) {
      this.setMainConfig();
    }
    this.tableColumnEditorBackendService
      .deleteTableVisibilityDetails(visibilityConfig.id)
      .subscribe((res) => this.getTableVisibilityDetails());
  }
  save() {
    let config: TableVisibilityPropertiesDto = new TableVisibilityPropertiesDto();
    config.mainConfig = false;
    config.label = this.configLabel;
    config.tableColumns = this.data.tableColumns;
    config.dynamicTableEnum = this.data.tableType;
    this.tableColumnEditorBackendService.saveTableVisibilityDetails(config).subscribe((res) => {
      this.getTableVisibilityDetails();
      this.cancelSaveConfig();
    });
  }
  applyConfig(visibilityConfig: TableVisibilityPropertiesDto) {
    this.tableDirective.visibilityConfig = visibilityConfig;
    this.tableColumnEditorBackendService.applyTableVisibilityPropertiesDto(visibilityConfig, this.tableColumns);
  }
  update() {
    let config: TableVisibilityPropertiesDto = new TableVisibilityPropertiesDto();
    config.id = this.editingConfigId;
    config.label = this.configLabel;
    this.tableColumnEditorBackendService.updateTableVisibilityDetails(config).subscribe((res) => {
      this.getTableVisibilityDetails();
      this.cancelSaveConfig();
    });
  }
  setMainConfig() {
    this.tableDirective.visibilityConfig = null;
    this.tableDirective.reloadColumns();
  }
  openSaveConfig() {
    this.saving = true;
  }

  cancelSaveConfig() {
    this.saving = false;
    this.updating = false;
    this.configLabel = '';
    this.editingConfigId = null;
  }

  openUpdateConfig(visibilityConfig: TableVisibilityPropertiesDto) {
    this.editingConfigId = visibilityConfig.id;
    this.configLabel = visibilityConfig.label;
    this.updating = true;
  }
}
