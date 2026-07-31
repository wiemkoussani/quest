import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { OverlayPanel } from 'primeng/overlaypanel';
import { isNil, isUndefined } from 'lodash';

@Component({
  selector: 'app-multiple-values-grid-column',
  templateUrl: './multiple-values-grid-column.component.html',
  styleUrls: ['./multiple-values-grid-column.component.css'],
})
/**
 * MultipleValuesGridColumnComponent will not open anything
 * please consider this view as a view only
 * don't inject the service that make http request
 */
export class MultipleValuesGridColumnComponent implements OnInit {
  @ViewChild('overlayPanel') overlayPanel: OverlayPanel;
  @Input() _classMode: classModeEnum = classModeEnum.simple;
  @Input() set classMode(classMode: classModeEnum) {
    this._classMode = classMode;
  }
  @Input() _valuesGridColumnList: any[] = [];
  @Input() _secondNameToBeExtracted: boolean = false;
  @Output() onComponentClick = new EventEmitter<boolean>();
  valuesGridColumns: any[];
  valuesGridColumnListRest: any[];
  valuesGridColumnRest: number;
  letterColors: any;
  list: any[];
  set valuesGridColumnList(values) {
    this._valuesGridColumnList = values;
    this.makeGridValuesDefaultClickable();
  }

  private makeGridValuesDefaultClickable() {
    this._valuesGridColumnList?.map((element) => {
      if (element.clickable == undefined) {
        element.clickable = true;
      }
    });
  }

  /**
   * @deprecated
   *
   * @param values
   */
  set secondNameToBeExtracted(values) {
    this._secondNameToBeExtracted = values;
  }

  constructor(private sanitizer: DomSanitizer) {
    this.valuesGridColumns = [];
  }
  ngOnInit() {
    this.valuesGridColumns = [];
    /**
     * please provide the valuesGridColumns like that [{id:number,name:string}]
     */
    if (!isNil(this._valuesGridColumnList) && isUndefined(this._valuesGridColumnList.length)) {
      this.valuesGridColumns.push(this._valuesGridColumnList);
    } else if (!isNil(this._valuesGridColumnList) && this._valuesGridColumnList.length > 0) {
      if (!isNil(this._valuesGridColumnList[0].firstName)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = `${valueGridColumn.firstName} ${valueGridColumn.lastName}`;
        });
      }
      if (!isNil(this._valuesGridColumnList[0].label)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.label;
        });
      }
      if (!isNil(this._valuesGridColumnList[0].sectorDto)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.sectorDto.name;
        });
      }
      if (!isNil(this._valuesGridColumnList[0].role)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.role;
        });
      }

      if (!isNil(this._valuesGridColumnList[0].sector)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.shortName ? valueGridColumn.shortName : valueGridColumn.name;
        });
      }

      if (!isNil(this._valuesGridColumnList[0].name)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          if (this._secondNameToBeExtracted) valueGridColumn.name = this.extractSecondName(valueGridColumn.name);
        });
      }

      if (!isNil(this._valuesGridColumnList[0].dealShortName)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.dealShortName;
        });
      }

      if (!isNil(this._valuesGridColumnList[0].source?.name)) {
        this._valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.source?.name;
          if (valueGridColumn.name != null) {
            valueGridColumn.name += ` : ${valueGridColumn.sourceType?.value}`;
          }
        });
      }

      this.valuesGridColumnRest = this._valuesGridColumnList.length - 2;
      this.valuesGridColumns = this._valuesGridColumnList.slice(0, 2);
      this.valuesGridColumnListRest = this._valuesGridColumnList.slice(2, this._valuesGridColumnList.length);
    }
    this.setColors();
  }

  setColors() {
    this.letterColors = {
      A: '#dda905',
      B: '#ff6633',
      C: '#3399cc',
      D: '#43c184',
      E: '#E85C2F',
      F: '#FFC1C1',
      G: '#BD1D33',
      H: '#006865',
      I: '#35ACA5',
      J: '#0707B1',
      K: '#979296',
      L: '#E82F80',
      M: '#36802D',
      N: '#839',
      O: '#FFA891',
      P: '#91298A',
      Q: '#A86887',
      R: '#E47127',
      S: '#B1075F',
      T: '#35AC',
      U: '#655',
      V: '#D57946',
      W: '#E5B900',
      X: '#E82F80',
      Y: '#912',
      Z: '#9D6AE4',
      '#': '#912',
    };
  }
  getColor(name) {
    var color = '';
    color = this.letterColors[name[0].toUpperCase()];
    const style = `background : ${color}`;
    return this.sanitizer.bypassSecurityTrustStyle(style);
  }
  showList(event, overlaypanel: OverlayPanel, entry: any[]) {
    this.list = [];
    this.list = [...entry];
    overlaypanel.toggle(event);
  }

  extractSecondName(name: any) {
    if (name.includes('-')) {
      const parts = name.split('-');
      name = parts[1].trim();
    }
    return name;
  }

  /**
   * one element form the provided gridValues
   * @param elemnt
   */
  onElementClick(element: any) {
    this.onComponentClick.emit(element);
  }
  classModeEnum = classModeEnum;

  onOverLayPanelClick(element: any) {
    this.onComponentClick.emit(element);
    this.overlayPanel.hide();
  }
}
export enum classModeEnum {
  simple = 'simple',
  clickable = 'clickable',
}
