import {
  AfterContentInit,
  AfterViewInit,
  Component,
  ContentChildren,
  EventEmitter,
  Input,
  OnInit,
  Output,
  QueryList,
  ViewChild,
} from '@angular/core';
import { SelectItem } from 'primeng/api';
import { isNil } from 'lodash';
import { RowElement, TableColumn, TableUtil, TemplateDictionary } from 'models-lib';
import { DataCellTemplate, TableDirective } from '../../directives';

@Component({
  selector: 'q-table',
  templateUrl: './table.component.html',
  styleUrls: ['./table.component.css'],
})
export class TableComponent implements OnInit, AfterContentInit, AfterViewInit {
  spinnerSpecialHeight = false;
  @ContentChildren(DataCellTemplate) templates: QueryList<DataCellTemplate>;
  @Input() value: any[] = [];
  @Input() totalRow: any;
  @Input() tableUtil: TableUtil;
  @Input() showSearchBar: boolean = true;
  @Input() tableHeight: string = '500px';
  @Input() tableWithDefaultHeader: boolean = true;
  @Input() searchId?: string;
  @ViewChild(TableDirective, { static: true }) tableDirective: TableDirective;
  @Output() onEdit: EventEmitter<RowElement> = new EventEmitter();
  @Output() td: EventEmitter<TableDirective> = new EventEmitter<TableDirective>();
  @Output() onPageLoad: EventEmitter<any> = new EventEmitter<any>();
  @Output() onEntityIndicatorsChange: EventEmitter<any> = new EventEmitter<any>();
  @Output() onPage: EventEmitter<any> = new EventEmitter<any>();
  @Input() items: any;
  @Input() isErrorAppear: boolean = true;
  templateDictionary: TemplateDictionary = {};
  rowsOptions: SelectItem[] = [
    { label: '20', value: 20 },
    { label: '50', value: 50 },
    { label: '100', value: 100 },
    { label: 'All', value: 2147483647 },
  ];
  _rowsNumber: number = 20;
  @Input() set rowsNumber(raw: number) {
    this._rowsNumber = raw;
    this.rowsOptions.unshift({ label: raw.toString(), value: raw });
    this.tableDirective.pageSize = raw;
    this.tableDirective.changePageSize({ value: raw });
  }
  backgroundColorOpacity: number = 0.1;
  hasAtLeastOneBckgndClrAttribute: boolean;
  isCustomSpinner = false;
  spinnerDefaultName = '';
  spinnerUniqueName = '';
  constructor() {}

  @Input() set SpinnerName(name: string) {
    this.isCustomSpinner = true;
    this.spinnerDefaultName = name;
    this.spinnerUniqueName = name + this.generateSpinnerUniqueName();
    this.tableDirective.name = this.spinnerUniqueName;
  }

  ngOnInit() {
    if (!this.isCustomSpinner) {
      this.generateDefaultSpinner();
    }
  }
  ngAfterViewInit(): void {
    this.td.emit(this.tableDirective);
  }

  ngAfterContentInit(): void {
    this.templates.forEach((item) => (this.templateDictionary[item.getType()] = item.template));
    this.spinnerSpecialHeight = this.isSpinnerSpecial(this.templates);
  }
  hexToRgb(hex) {
    this.hasAtLeastOneBckgndClrAttribute = this.value.some((elt) => !isNil(elt.backgroundColor));
    var result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex);
    var rgb = result
      ? {
          r: parseInt(result[1], 16),
          g: parseInt(result[2], 16),
          b: parseInt(result[3], 16),
        }
      : null;
    return rgb != null
      ? `rgb(${rgb.r},${rgb.g},${rgb.b},${this.backgroundColorOpacity})`
      : this.hasAtLeastOneBckgndClrAttribute
      ? 'inherit'
      : null;
  }

  editRow(rowData: unknown, rowIndex: number) {
    this.onEdit.emit({ entity: rowData, index: rowIndex });
  }

  onSort(field: string) {
    this.tableDirective.sort(field);
  }

  onGroupBy(field: string) {
    this.tableDirective.groupBy(field);
    this.tableDirective.reOrderColumns(field);
  }

  getStyleDynamically(rowData: any) {
    if (rowData == null) return '';
    return rowData.backgroundColor ? `background-color:${this.hexToRgb(rowData.backgroundColor)} !important` : '';
  }
  getColspanNoRecord() {
    let visibleColumns = this.tableDirective.tableColumns.filter(
      (col) => !col.invisible && !col.toggledInvisible && col.clientVisible && col.styleClass != 'Hidden',
    );
    return this.tableWithDefaultHeader ? visibleColumns.length : visibleColumns.length - 1;
  }
  generateDefaultSpinner() {
    this.spinnerUniqueName = this.generateSpinnerUniqueName();
    this.tableDirective.name = this.spinnerUniqueName;
  }
  generateSpinnerUniqueName() {
    return Math.random().toString(16).slice(2);
  }
  isSpinnerSpecial(templates: QueryList<DataCellTemplate>) {
    return templates.some((temp) => temp.name == 'header');
  }

  ungroup(tableColumn: TableColumn) {
    tableColumn.toggledInvisible = false;
    this.tableDirective.isGroupByClicked = false;
    this.tableDirective.tableColumns = this.tableDirective.tableUtil.initializeColumns();
    this.tableDirective.applyCurrentTableVisibilityPropertiesDto();
    this.tableDirective.reloadTable();
  }
}
