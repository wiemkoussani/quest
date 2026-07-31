import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { FeesDto } from '../models/fees-dto';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { FeesFilter } from '../models/fees-filter';
import { isNil } from 'lodash';
import { PageQuery, TableColumn, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { TableConfig } from '../fees-config';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { TableColumnFilterUtilService } from '../../utils/services/table/TableColumnFilterUtilService';
import { TableColumnFeesHistoryService } from './table-column-fees-history.service';

@Injectable()
export class FeesService extends BaseHttpService {
  filter: BehaviorSubject<FeesFilter> = new BehaviorSubject<FeesFilter>(new FeesFilter());
  private isGlobal: boolean;
  private tableType: ComponentIdentifierForVisibilityEnum;

  constructor(
    private http: HttpClient,
    private translate: TranslateService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private featureToggleService: FeatureToggleService,
  ) {
    super('');
  }

  setFields(data) {
    console.log(data);
    this.isGlobal = data.isGlobal;
    let filter = new FeesFilter();
    filter.revisionId = isNil(data.revisionId) ? 0 : data.revisionId;
    if (data.isByDeal) {
      filter.dealId = data.deal.id;
    }
    this.filter.next(filter);
  }

  loadFeesPage = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();

    const revisionId = currentFilter.revisionId ? currentFilter.revisionId : 0;
    let uri = `${this.baseResourceURI}/portfolios/fees/page/revision/${revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  getFeesTableColumns = () => {
    let tableColumns: TableColumn[] = TableConfig.getFeesTableColumns(this.featureToggleService);
    this.tableType = ComponentIdentifierForVisibilityEnum.FEES;
    if (this.isGlobal) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(
        TableConfig.getFeesTableColumns(this.featureToggleService),
        'header',
        [TableConfig.localCurrency, TableConfig.equivalentInEuro],
      );
      return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.tableType, tableColumns);
    }
    if (!this.isGlobal) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(
        TableConfig.getFeesTableColumns(this.featureToggleService),
        'header',
        [TableConfig.companyName, TableConfig.fundName],
      );
      return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.tableType, tableColumns);
    }
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.tableType, tableColumns);
  };

  getTableType() {
    return this.tableType;
  }

  public saveFeesByDeal(dealId: number, data: FeesDto) {
    let uri = `${this.baseResourceURI}/deal-companies/fees/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }

  public saveFees(data: FeesDto) {
    let uri = `${this.baseResourceURI}/portfolios/fees`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }

  public getFeesParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/fees`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public checkCompanyFundExistence(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/validation/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/companies/${companyId}`, options);
  }

  public deleteFees(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/fees/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  }

  public exportAllRegisterFees() {
    let uri = `${this.baseResourceURI}/portfolios/fees/export/register/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, options);
  }
  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
  getFeesTotalSummary = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();

    let uri = `${this.baseResourceURI}/portfolios/fees/summary`;
    let options = { ...this.options };
    let params: any = {};

    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  getFeesHistoryTableColumns(): TableColumn[] {
    return TableColumnFeesHistoryService.getFeesHistoryTableColumns(this.featureToggleService);
  }
}
