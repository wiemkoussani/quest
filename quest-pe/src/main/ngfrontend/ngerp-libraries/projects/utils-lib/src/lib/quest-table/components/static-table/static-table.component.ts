import {
  AfterContentInit,
  AfterViewInit,
  Component,
  ContentChild,
  ContentChildren,
  EventEmitter,
  Input,
  OnInit,
  Output,
  QueryList,
  ViewChild,
} from '@angular/core';
import { TableColumnEditorWindowComponent } from '../table-column-editor-window/table-column-editor-window.component';
import { WindowConfigService, WindowService, INTRO_CONFIG_ADMINISTRATION } from 'window-lib';
import { RowElement, speedDialItemType, STableConfig, TableColumn, TemplateDictionary } from 'models-lib';
import { DataCellTemplate } from '../../directives';
import { TableButtonsDirective } from '../table-buttons.directive';
import { GeneralConfigUtils } from '../../utils/general-config-utils';
import { X_SMALL } from '../../../config/core.config';
import { Table } from 'primeng/table';

const defaultSTableConfig: STableConfig = {
  includeVisibilityModification: true,
  includePagination: true,
  rowNumberPerPage: 20,
  includeSort: true,
  isNoRecordsVisible: false,
  maxHeight: '400px',
  isSearchEnabled: false,
  isExportEnabled: false,
};

@Component({
  selector: 's-table',
  templateUrl: './static-table.component.html',
  styleUrls: ['./static-table.component.css'],
})
export class StaticTableComponent<T> implements OnInit, AfterContentInit, AfterViewInit {
  @ContentChildren(DataCellTemplate) templates: QueryList<DataCellTemplate>;
  @ContentChild(TableButtonsDirective) injectedButtons!: TableButtonsDirective;
  @ViewChild('table') table: Table;
  _sTableConfig: STableConfig = defaultSTableConfig;
  @Input() set sTableConfig(sTableConfig: STableConfig) {
    this._sTableConfig = { ...defaultSTableConfig, ...sTableConfig };
  }
  @Output() onEdit: EventEmitter<RowElement> = new EventEmitter();
  @Input() elements: T[] = [];
  _tableColumns: TableColumn[] = [];
  @Input() set tableColumns(tableColumns: TableColumn[]) {
    this._tableColumns = tableColumns;
  }

  @Output() onTableColumnVisibilityChange: EventEmitter<TableColumn> = new EventEmitter<TableColumn>();
  speedDialItems: speedDialItemType[];
  templateDictionary: TemplateDictionary = {};
  @Input() displayRowsOnCondition = true;
  isViewInit = false;

  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  ngAfterViewInit(): void {
    this.isViewInit = true;
  }

  ngOnInit(): void {
    this.initSpeedDialButtons();
  }

  ngAfterContentInit(): void {
    this.addInjectedTemplateToDictionary();
  }

  private addInjectedTemplateToDictionary() {
    this.templates.forEach((item) => (this.templateDictionary[item.getType()] = item.template));
  }

  extract(entity: T, tableColumn: TableColumn): string {
    return GeneralConfigUtils.getFieldValue(entity, tableColumn.field);
  }

  async initSpeedDialButtons() {
    this.speedDialItems = [
      {
        visible: this._sTableConfig.includeVisibilityModification,
        icon: 'fas fa-glasses',
        command: () => {
          this.openTableEditor();
        },
      },
      {
        visible: this._sTableConfig.isExportEnabled,
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportCsv();
        },
      },
    ];
  }

  openTableEditor() {
    let windowConf = { ...X_SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.columnConfiguration;
    this.windowService
      .openWindow(
        TableColumnEditorWindowComponent,
        { tableColumns: this._tableColumns },
        this.windowConfigService.createConfig(windowConf, 'Column Editor'),
      )
      .then((tableEditor) => {
        tableEditor.onDataChange.subscribe((tableColumn: TableColumn) => {
          this.onTableColumnVisibilityChange.emit(tableColumn);
          this._tableColumns.find((tableColum) => tableColum.template === tableColumn.template).invisible =
            tableColumn.invisible;
        });
      });
  }
  exportCsv() {
    this.table.exportCSV();
  }

  get RowSpanColNumbers() {
    return this.injectedButtons
      ? this._tableColumns.filter((col) => !col.invisible && col.clientVisible && !col.toggledInvisible).length + 1
      : this._tableColumns.filter((col) => !col.invisible && col.clientVisible && !col.toggledInvisible).length;
  }

  getStyleDynamic() {
    let buttonWidthInPixel = 42;
    let style = { width: '120px' };
    this.injectedButtons.buttonNumber
      ? (style['width'] = `${(buttonWidthInPixel * this.injectedButtons.buttonNumber).toString()}px`)
      : true;
    return style;
  }

  get searchElements() {
    return this._tableColumns.map((col) => col.field);
  }

  editRow(rowData: unknown, rowIndex: number) {
    this.onEdit.emit({ entity: rowData, index: rowIndex });
  }
}
