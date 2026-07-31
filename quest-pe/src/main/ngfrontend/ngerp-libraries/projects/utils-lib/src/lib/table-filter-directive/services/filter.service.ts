import { Injectable } from '@angular/core';
import { isNil } from 'lodash';
import { DatePipe } from '@angular/common';

@Injectable({
  providedIn: 'root',
})
export class FilterService {
  constructor(private datePipe: DatePipe) {}

  public filter(dataPage: any[], fields: any[], word: string): any[] {
    let filteredData: any[] = [];
    dataPage
      .filter((row) => this.searchObjectFields(row, fields, word) == true)
      .map((entry) => {
        filteredData.push(entry);
      });
    return filteredData;
  }

  private searchObjectFields(row, fields, word): boolean {
    let aux: boolean = false;
    fields.map((field) => {
      let attributes: any[] = [];
      if (field.indexOf('.') != -1) {
        attributes = field.split('.');
        if (this.isDefinedField(attributes, row) == true) {
          if (this.constructField(attributes, row).toString().toLowerCase().includes(word.toLowerCase())) {
            aux = true;
          }
        }
      } else if (field.indexOf('-') != -1) {
        attributes = field.split('-');
        row[attributes[0]]
          .filter((entry) => entry[attributes[1]].toString().toLowerCase().includes(word.toLowerCase()))
          .map(() => (aux = true));
      } else if (!isNil(row[field])) {
        if (row[field] instanceof Date) {
          let dateString: string = this.datePipe.transform(row[field], 'dd/MM/yyyy');
          if (dateString.toString().toLowerCase().includes(word.toLowerCase())) {
            aux = true;
          }
        } else if (row[field].toString().toLowerCase().includes(word.toLowerCase())) {
          aux = true;
        }
      }
    });
    return aux;
  }

  private isDefinedField(fields: any[], entity): boolean {
    let isDefined: boolean = false;
    if (!isNil(entity[fields[0]])) {
      isDefined = fields.length == 1 ? true : this.isDefinedField(fields.slice(1, fields.length), entity[fields[0]]);
    } else {
      isDefined = false;
    }
    return isDefined;
  }

  private constructField(fields: any[], entity): any {
    let obj: any = entity;
    fields.map((field) => {
      obj = obj[field];
    });
    return obj;
  }
}
