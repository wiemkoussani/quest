import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { FundRaisingFilters } from '../models/fund-raising-filters';
import { TableConfig } from '../fund-raising-opportunity.config';
import { Contact, PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { concatMap, switchMap, tap } from 'rxjs/operators';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { TableColumn } from '../../utils/models/table-column';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableColumnFilterUtilService } from '../../utils/services/table/TableColumnFilterUtilService';
import { saveAs } from 'file-saver';
import { TableDirective } from 'utils-lib';
import { ExportBackendService } from '../../utils/services/export/export.backend.service';

@Injectable()
export class FundRaisingOpportunityService extends BaseHttpService {
  filter: BehaviorSubject<FundRaisingFilters> = new BehaviorSubject<FundRaisingFilters>(new FundRaisingFilters());
  private investorRelated: boolean;
  private fundRelated: boolean;
  private investorVehicleRelated: boolean;
  private currentDynamicTableType: ComponentIdentifierForVisibilityEnum;

  constructor(
    private http: HttpClient,
    private exportBackendService: ExportBackendService,
    private featureToggleService: FeatureToggleService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private translate: TranslateService,
    private auditsService: AuditsService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  setFields(data) {
    this.investorVehicleRelated = data.investorVehicle;
    this.investorRelated = data.investorRelated;
    this.fundRelated = data.fundRelated;
    let filter = new FundRaisingFilters();
    filter.readonly = data.readOnly;
    filter.revisionNumber = data.revisionId;
    filter.entityId = data.id;
    if (data.fundRelated) {
      filter.fund.push({ id: data.fund.id });
      this.filter.next(filter);
    }
    if (data.investorRelated) {
      filter.investor.push(data.investor);
      this.filter.next(filter);
    }
    if (data.investorVehicleRelated) {
      filter.investorVehicle.push(data.investorVehicle ? data.investorVehicle : data.entity);
      this.filter.next(filter);
    }
  }

  getFrTableColumns = () => {
    let tableColumns: TableColumn[] = [];
    this.currentDynamicTableType = ComponentIdentifierForVisibilityEnum.FUNDRAISING;
    tableColumns = TableConfig.getFundRaisingTableColumns(this.featureToggleService);
    if (this.fundRelated) {
      tableColumns = this.tableColumnFilterUtilService.removeColumnsWithHeaderEqual(tableColumns);
      return this.tableColumnEditorBackendService.getTableColumnsDynamically(
        this.currentDynamicTableType,
        tableColumns,
      );
    }
    if (this.investorRelated || this.investorVehicleRelated) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(tableColumns, 'header', [
        TableConfig.investor,
      ]);
      return this.tableColumnEditorBackendService.getTableColumnsDynamically(
        this.currentDynamicTableType,
        tableColumns,
      );
    }
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.currentDynamicTableType, tableColumns);
  };

  getDynamicTableColumnEnum() {
    return this.currentDynamicTableType;
  }

  loadFundRaisingPage = (requestedPage: PageQuery): Observable<any> => {
    let uri;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (currentFilter.readonly) {
      uri = `${this.baseResourceURI}/fund-raisings/page/revision`;
      params.revisionId = currentFilter.revisionNumber;
    } else {
      uri = `${this.baseResourceURI}/fund-raisings/page`;
      !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
      if (!isNil(requestedPage.sortOrder)) {
        params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
      !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  public saveFundRaisingOpportunity(fundRaising: any): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fundRaising, options);
  }

  public deleteFundRaising(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  public checkFundRaisingExistenceByFundIdAndInvestorId(fundId: number, investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/fund-investor-exist`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (fundId != null) {
      params.fundId = fundId;
    }
    if (investorId != null) {
      params.investorId = investorId;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public checkFundRaisingExistenceByFundIdInvestorIdAndVehicleId(
    fundId: number,
    investorId: number,
    investorVehicleId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/fund-investor-vehicle-exist`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (fundId != null) {
      params.fundId = fundId;
    }
    if (investorId != null) {
      params.investorId = investorId;
    }
    if (investorVehicleId != null) {
      params.investorVehicleId = investorVehicleId;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFund(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getActionParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-raisings/action`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundRaisingById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getFundRaisingDetails(fundRaisingId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/details/${fundRaisingId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAllSnapshotsByStatus(page: number = null, itemsPerPage: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/snapshots`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getSnapshotsByStatus(page: number, itemsPerPage: number, paramId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/snapshots/status`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    if (paramId != null) {
      params.status = paramId;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredFundRaisingSnapshots(filter: any, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/snapshots/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public getFilteredSnapshotsByStatus(
    filter: any,
    page: number,
    itemsPerPage: number,
    paramId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/snapshots/status/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    if (paramId != null) {
      params.status = paramId;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }
  uri = `${this.baseResourceURI}/fund-raisings/export`;

  downloadFile(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.http.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.http.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  saveAs(data: Blob, csv: string) {
    saveAs(data, csv);
  }
}
