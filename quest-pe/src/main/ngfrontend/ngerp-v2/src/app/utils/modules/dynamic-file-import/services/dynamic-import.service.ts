import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../../services/base-http.service';
import { MatchingInfo } from '../models/matchingInfo';
import { EntitiesToSave } from '../models/entitiesToSave';
import { ImportTask } from '../models/importTask';
import { MatchingConfig } from '../models/matchingConfig';
import { ImportUtil } from '../utils/importUtil';
import { ImportInfoEnum } from '../models/importInfoEnum';
import { NoticeInfo } from '../models/noticeInfo';

@Injectable({
  providedIn: 'root',
})
export class DynamicImportService extends BaseHttpService {
  importUtil: ImportUtil;

  constructor(private http: HttpClient) {
    super('');
    this.importUtil = new ImportUtil();
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/files`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    return this.http.post(uri, formData, {
      withCredentials: true,
      responseType: 'text',
    });
  }

  public getSheetsAndColumnsFromFile(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/files/sheets-and-columns/`;
    return this.http.get(uri + id, {
      withCredentials: true,
    });
  }

  public getTemplateFromFile(matchingInfo: MatchingInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/import/templates/files`;
    return this.http.post(uri, matchingInfo, {
      withCredentials: true,
    });
  }

  public getNoticeTemplateFromFile(noticeInfo: NoticeInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/import/notices/templates/files`;
    return this.http.post(uri, noticeInfo, {
      withCredentials: true,
    });
  }

  public getShareholdingTemplate(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/shareholders/templates/`;
    return this.http.get(uri + id, {
      withCredentials: true,
    });
  }

  public exportTemplate(typeURI: string): Observable<any> {
    let uri = `${this.baseResourceURI}/import/${typeURI}/templates/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, null, options);
  }

  public sendFileExcessRowsNotification(matchingInfo: MatchingInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/import/files/rows-excess`;
    return this.http.post(uri, matchingInfo, {
      withCredentials: true,
    });
  }

  public importGeneratedTemplate(file: any, id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/templates`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    formData.append('id', id.toString());
    return this.http.post(uri, formData, {
      withCredentials: true,
    });
  }

  public getTemplateColumns(type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/import/${this.importUtil.getImportInfo(
      type,
      ImportInfoEnum.IMPORTURI,
    )}/templates/fields`;
    return this.http.get(uri, {
      withCredentials: true,
    });
  }

  public getEntitiesDynamic(id: number, type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/import/${this.importUtil.getImportInfo(
      type,
      ImportInfoEnum.IMPORTURI,
    )}/templates/`;
    return this.http.get(uri + id, { withCredentials: true });
  }

  public getShareHoldingDynamic(id: number, type: string, capTableName: string, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/${this.importUtil.getImportInfo(
      type,
      ImportInfoEnum.IMPORTURI,
    )}/templates/`;
    return this.http.get(`${uri + id}/${capTableName}/${companyId}`, { withCredentials: true });
  }

  public importEntitiesDynamic(entities: EntitiesToSave, type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/import/${this.importUtil.getImportInfo(type, ImportInfoEnum.IMPORTURI)}/dynamic`;
    return this.http.post(uri, entities, { withCredentials: true });
  }

  public deleteImportFiles(fileId: number, templateId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/files`;
    return this.http.delete(`${uri + fileId}/templates${templateId}`, { withCredentials: true });
  }

  public saveImportTask(task: ImportTask): Observable<any> {
    let uri = `${this.baseResourceURI}/import/tasks`;
    return this.http.post(uri, task, { withCredentials: true });
  }

  public getImportTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/tasks/`;
    return this.http.get(uri + id, { withCredentials: true });
  }

  public getImportTaskCreationDate(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/tasks/date/`;
    return this.http.get(uri + id, { withCredentials: true });
  }

  public getImportTasks(): Observable<any> {
    let uri = `${this.baseResourceURI}/import/tasks/all`;
    return this.http.get(uri, { withCredentials: true });
  }

  public deleteImportTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/tasks/`;
    return this.http.delete(uri + id, { withCredentials: true });
  }

  public getImportFileName(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/name/`;
    return this.http.get(uri + id, { withCredentials: true, responseType: 'text' });
  }

  public saveImportMatching(matching: MatchingConfig): Observable<any> {
    let uri = `${this.baseResourceURI}/import/matching`;
    return this.http.post(uri, matching, { withCredentials: true });
  }



  public getImportMatchingsByType(type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/import/matching/all/`;
    return this.http.get(uri + type, { withCredentials: true });
  }

  public deleteImportMatching(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/matching/`;
    return this.http.delete(uri + id, { withCredentials: true });
  }

  // downloadFile(id: number): Observable<Blob> {
  //     let uri = this.baseResourceURI + '/files/download/';
  //     return this.http.get(uri + id, {
  //         responseType: 'blob',
  //         headers: this.options,
  //         withCredentials: true
  //     });
  // }
}
