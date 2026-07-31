import { Injectable } from '@angular/core';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { isNil } from 'lodash';
import { AuditsService } from '../../utils/services/audits.service';

@Injectable({
  providedIn: 'root',
})
export class ShareholdingService extends BaseHttpService {
  getShareholdingByStructure(id: any, entityType: any, selectedStructure: any): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = selectedStructure;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  getShareholdingByStructureAtSpecificRevision(
    id: any,
    revisionId: any,
    entityType: any,
    selectedStructure: any,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/${id}/revision/${revisionId}/`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = selectedStructure;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  constructor(private http: HttpClient, private auditsService: AuditsService) {
    super('');
  }

  addShareholder(dealId: number, shareholderReq: any, entityType, name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/shareholders/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = name;
    options.params = params;
    return this.http.post(uri, shareholderReq, options);
  }
  addOperation(dealId: number, operationReq: any, entityType, selectedStructure: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/operations/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = selectedStructure;
    options.params = params;
    return this.http.post(uri, operationReq, options);
  }
  getShareholding(entityId: number, name: string, entityType: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = name;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getShareholdingLastEventOnly(
    id: number,
    revisionId: number,
    name: string,
    entityType: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.isLastEventOnly = true;
    params.name = name;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  getCaptableInfoNames(entityId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/info/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getCaptableInfoNamesAtSpecificRevision(entityId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/info/${entityId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getCaptable(entityId: number, capableName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/${entityId}`;
    const params: any = {};
    let options = { ...this.options };
    params.name = capableName;
    options.params = params;

    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  editRecord(dealId: number, record: any, entityType): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/records/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    options.params = params;
    return this.http.put<Observable<any>>(uri, record, options);
  }

  removeShareholdingEvent(dealId: number, eventId: number, entityType, capTableName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/operations/${dealId}/${eventId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = capTableName;
    options.params = params;
    return this.http.delete<Observable<any>>(uri, options);
  }

  removeShareholder(dealId: number, shareholderId: number, entityType, name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/shareholders/${dealId}/${shareholderId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = name;
    options.params = params;
    return this.http.delete<Observable<any>>(uri, options);
  }

  editAmount(dealId: number, eventId: number, amount: any, entityType): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/record/v2/${dealId}/events/${eventId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    options.params = params;
    return this.http.put<Observable<any>>(uri, amount, options);
  }
  exportCapTable(dealId: number, entityType: string, fundName: string, companyName: string, selectedStructure: string) {
    let uri = `${this.baseResourceURI}/shareholding/v2/export/cap-tables/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    params.name = selectedStructure;
    params.dealId = dealId;
    params.entityType = entityType;
    params.fundName = fundName;
    params.companyName = companyName;
    options.params = params;
    options.withCredentials = true;

    this.http
      .get<Observable<any>>(uri, options)
      .pipe(
        switchMap((document: any) => this.downloadDocument(document['id'])),
        tap((document) => {
          const data = new Blob([document], {
            type: 'application/octet-stream',
          });
          saveAs(data, 'capTable.xlsx');
        }),
      )
      .subscribe();
  }
  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.http.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }
  saveCaptableInfoNames(dealId: number, capTableReq: any): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/info/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    options.params = params;
    return this.http.post(uri, capTableReq, options);
  }
  updateCaptableInfoNames(dealId: number, capTableReq: any): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/info/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    options.params = params;
    return this.http.post(uri, capTableReq, options);
  }
  removeCaptableInfo(dealId: number, name: any): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/info/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.name = name;
    options.params = params;
    return this.http.delete<Observable<any>>(uri, options);
  }
  public getShareholdingByEventId(id: number, eventId: number, name: any, entityType: string): Observable<any> {
    let uri = `${this.baseResourceURI}/shareholding/v2/${id}/${eventId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    const params: any = {};
    params.entityType = entityType;
    params.name = name;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public convertShareholdingToHighchartsSeries(data: any, Highcharts: any) {
    const series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      innerSize: string;
      dataLabels: any;
    }[] = [];
    const dataLabels = {
      formatter() {
        return this.y > 100 ? `${this.point.name}<br>  ${(Math.round(this.point.y * 100) / 100).toFixed(0)}%` : null;
      },
      color: '#ffffff',
      distance: -30,
    };
    const hasEvent = data.events[0] != undefined;
    if (hasEvent) {
      const numberOfLevels = this.getNumberOflevels(data);
      ShareholdingService.initSeries(series, numberOfLevels, dataLabels);
      const shareholdersNodeList: ShareholdingNode[] = data.shareholders;
      shareholdersNodeList.map((node, index) => {
        let sharesVal = data.events[0].shareholdingRecords.find((record) => record.shareholder.id == node.id);
        if (!isNil(sharesVal)) {
          let shares = sharesVal.sharesPercentage;
          series
            .find((serie) => serie.name == '0')
            .data.push({
              name: node.shareholderInfo.name,
              y: shares,
              color: Highcharts.getOptions().colors[index],
            });
          this.fillGrandChildren(series, index, node.indirectShareholdersList, 1, shares, Highcharts);
        }
      });
    }
    return series;
  }

  private fillGrandChildren(
    series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      dataLabels: any;
    }[],
    index: number,
    indirectShareholdersList: ShareholdingNode[],
    level: number,
    shares: number,
    Highcharts: any,
  ) {
    if (indirectShareholdersList.length == 0 && series.find((serie) => serie.name == `${level}`) != undefined) {
      series.find((serie) => serie.name == `${level}`).data.push({ name: '', y: shares, color: '#FFF' });
      this.fillGrandChildren(series, index, indirectShareholdersList, level + 1, shares, Highcharts);
    } else {
      indirectShareholdersList.map((node) => {
        const shares = node.indirectRecordsByEventDto[0].sharesPercentage;
        series
          .find((serie) => serie.name == `${level}`)
          .data.push({
            name: node.shareholderInfo.name,
            y: shares,
            color: Highcharts.getOptions().colors[index],
          });
        this.fillGrandChildren(series, index, node.indirectShareholdersList, level + 1, shares, Highcharts);
      });
    }
  }

  private getNumberOflevels(data: any) {
    return this.getArrayDepth(data.shareholders);
  }

  private static initSeries(
    series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      innerSize: string;
      dataLabels: any;
    }[],
    numberOfLevel: number,
    dataLabels,
  ) {
    for (let i = 0; i < numberOfLevel; i++) {
      const size = i == 0 ? 80 : ShareholdingService.calculateSize(i, numberOfLevel);
      const firstLevelDataLabels = {
        formatter() {
          return this.y > 1 ? `${this.point.name}<br> ${(Math.round(this.point.y * 100) / 100).toFixed(0)}%` : null;
        },
        color: '#ffffff',
        distance: 20,
      };
      series.push({
        name: `${i}`,
        data: [],
        size: `${size}%`,
        innerSize: i == 0 ? '20%' : '80%',
        dataLabels: i == 0 ? firstLevelDataLabels : dataLabels,
      });
    }
  }
  public static calculateSize(i: number, numberOfLevel: number) {
    const step = 20 / (numberOfLevel - 1);
    return 80 + step * i;
  }
  getArrayDepth = (arr) => {
    return Array.isArray(arr)
      ? 1 + Math.max(...arr.map(this.getArrayDepth))
      : Array.isArray(arr.indirectShareholdersList) && arr.indirectShareholdersList.length
      ? 1 + Math.max(...arr.indirectShareholdersList.map(this.getArrayDepth))
      : 0;
  };
}
interface ShareholdingNode {
  id: number;
  shareholderInfo: { id: number; name: string };
  indirectShareholdersList: ShareholdingNode[];
  indirectRecordsByEventDto: { event: any; sharesPercentage: number }[];
}
