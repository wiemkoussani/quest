import { Component, OnInit, Input } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { OverlayPanel } from 'primeng/overlaypanel';
import { isNil, isUndefined } from 'lodash';

@Component({
  selector: 'app-multiple-values-grid-column',
  templateUrl: './multiple-values-grid-column.component.html',
  styleUrls: ['./multiple-values-grid-column.component.css'],
})
export class MultipleValuesGridColumnComponent implements OnInit {
  @Input() valuesGridColumnList: any[];
  valuesGridColumns: any[];
  valuesGridColumnRest: number;

  letterColors: any;
  list: any[];

  constructor(private sanitizer: DomSanitizer) {
    this.valuesGridColumns = [];
  }

  ngOnInit() {
    if (isUndefined(this.valuesGridColumnList.length)) {
      this.valuesGridColumns.push(this.valuesGridColumnList);
    } else if (this.valuesGridColumnList.length > 0) {
      if (!isNil(this.valuesGridColumnList[0].firstName)) {
        this.valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = `${valueGridColumn.firstName} ${valueGridColumn.lastName}`;
          if (!isNil(valueGridColumn.employedBy)) valueGridColumn.type = 'CONTACT';
        });
      }
      if (!isNil(this.valuesGridColumnList[0].institutionName)) {
        this.valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.institutionName;
          valueGridColumn.type = 'INVESTOR';
        });
      }
      if (!isNil(this.valuesGridColumnList[0].sectorDto)) {
        this.valuesGridColumnList.map((valueGridColumn) => {
          valueGridColumn.name = valueGridColumn.sectorDto.name;
          valueGridColumn.type = 'SECTOR';
        });
      }

      this.valuesGridColumnRest = this.valuesGridColumnList.length - 2;
      this.valuesGridColumns = this.valuesGridColumnList.slice(0, 2);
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
}
