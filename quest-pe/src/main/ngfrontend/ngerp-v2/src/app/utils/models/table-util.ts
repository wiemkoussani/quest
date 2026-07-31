import { isNil } from 'lodash';
import { noop, Observable, of } from 'rxjs';
import { PageQuery } from '../../deliverables/models/PageQuery';
import { TableColumn } from './table-column';

type loadEntityPageFunctionType = (page: PageQuery, other?: any) => Observable<any>;

export class TableUtil {
  loadEntityPage: loadEntityPageFunctionType = (page: PageQuery) => {
    return of(page);
  };
  loadEntityTotalIndicators: Function = () => {};
  initializeColumns: () => TableColumn[] = () => {
    return [];
  };
  converter: Function = (entry) => {
    return entry;
  };
  fieldMapping: Map<string, string> = new Map();

  constructor(
    loadEntityPage?: loadEntityPageFunctionType,
    initializeColumns?: () => TableColumn[],
    converter?: Function,
    fieldMapping?: Map<string, string>,
    loadEntityTotalIndicators?: Function,
  ) {
    this.loadEntityPage = loadEntityPage;
    this.initializeColumns = initializeColumns;
    this.loadEntityTotalIndicators = loadEntityTotalIndicators;
    !isNil(converter) ? (this.converter = converter) : noop();
    this.fieldMapping = fieldMapping;
  }
}
