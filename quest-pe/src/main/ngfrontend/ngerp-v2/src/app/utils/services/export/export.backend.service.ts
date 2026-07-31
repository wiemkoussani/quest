import { Injectable } from '@angular/core';
import { TableColumn } from '../../models/table-column';
import { from, Observable, of } from 'rxjs';
import { concatMap, map, mergeMap, switchMap, toArray } from 'rxjs/operators';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { TableDirective } from 'utils-lib';
import { PageQuery } from 'models-lib';
import { BaseHttpService } from '../base-http.service';
import { saveAs } from 'file-saver';
import { httpOptions } from '../../models/http/httpOptions';

export interface Document {
  id: number;
}

export interface exportVisibilityDto {
  headerKey: string;
  fieldName: string;
  translatedHeader: string;
  isColumnInvisible: boolean;
}
export interface exportDto<T, K> {
  exportVisibilityListDto: K;
  filterDto: T;
}

@Injectable({
  providedIn: 'root',
})
export class ExportBackendService extends BaseHttpService {
  constructor(private translateService: TranslateService, private http: HttpClient) {
    super('');
  }

  public getExportDtoFromTableColumnsAndFilter$<T>(tableColumnsToExport: TableColumn[], filterValue: T) {
    let exportVisibilityDtoList$ = from(tableColumnsToExport).pipe(
      map((tableColumn) => {
        return {
          headerKey: tableColumn.header,
          fieldName: tableColumn.field,
          translatedHeader: tableColumn.header,
          isColumnInvisible: tableColumn.invisible || !tableColumn.clientVisible || tableColumn.toggledInvisible,
        } as exportVisibilityDto;
      }),
      mergeMap((initialExportDto) => {
        return this.translateService.get(initialExportDto.translatedHeader).pipe(
          map((translatedItem) => {
            return { ...initialExportDto, translatedHeader: translatedItem } as exportVisibilityDto;
          }),
        );
      }),
      toArray(),
    );
    return exportVisibilityDtoList$.pipe(
      mergeMap((exportVisibilityDtoList) =>
        of(filterValue).pipe(
          map((filter) => {
            if (filter === null) {
              return {
                exportVisibilityListDto: exportVisibilityDtoList,
              } as exportDto<null, exportVisibilityDto[]>;
            }
            return {
              filterDto: filter,
              exportVisibilityListDto: exportVisibilityDtoList,
            } as exportDto<typeof filter, exportVisibilityDto[]>;
          }),
        ),
      ),
    );
  }

  exportEntity<K>(
    searchTerm: string,
    entityName: string,
    filterValue: K,
    tableColumns: TableColumn[],
    csvName: string,
    otherParams: HttpParams = null,
  ) {
    let exportDto$ = this.getExportDtoFromTableColumnsAndFilter$(tableColumns, filterValue);

    let uri = `${this.baseResourceURI}/${entityName}/export`;
    let options = { ...this.options };
    let params: any = { ...otherParams };

    params.searchTerm = searchTerm ?? '';
    options.params = params;
    options.withCredentials = true;

    let exportContacts$ = exportDto$.pipe(
      concatMap((dto) => this.http.post<Document>(uri, dto, options as httpOptions)),
    );

    return exportContacts$.pipe(
      switchMap((document) => this.downloadFile(document['id'])),
      map((document) => {
        const data = new Blob([document], {
          type: 'application/octet-stream',
        });
        this.saveAs(data, csvName);
        return data;
      }),
    );
  }

  private downloadFile(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    const headers = new HttpHeaders({
      Accept: 'application/octet-stream',
    });
    return this.http.get(uri + id, {
      responseType: 'blob',
      headers,
      withCredentials: true,
    });
  }

  private saveAs(data: Blob, csv: string) {
    saveAs(data, csv);
  }
}
