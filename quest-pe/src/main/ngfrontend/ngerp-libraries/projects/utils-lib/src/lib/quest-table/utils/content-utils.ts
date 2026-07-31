import { DatePipe } from '@angular/common';
import { GeneralConfigUtils } from './general-config-utils';
import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class ContentUtil {
  public static getTransformedValue(tableColumn: TableColumn, entity: unknown): string {
    if (tableColumn.pipeTransformer instanceof DatePipe) {
      return tableColumn.pipeTransformer.transform(
        GeneralConfigUtils.getFieldValue(entity, tableColumn.dtoField),
        'dd/MM/yyyy',
      );
    }
    return tableColumn.pipeTransformer !== null
      ? tableColumn.pipeTransformer.transform(GeneralConfigUtils.getFieldValue(entity, tableColumn.dtoField))
      : GeneralConfigUtils.getFieldValue(entity, tableColumn.dtoField);
  }
}
