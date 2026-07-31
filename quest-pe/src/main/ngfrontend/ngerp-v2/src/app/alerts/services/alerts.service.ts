import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { Alert } from '../models/alert';
import { AlertFilter } from '../models/alert-filter';
import { PageRequest } from '../../utils/models/page-request';
import { isNil } from 'lodash';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { TableConfig } from '../alerts-config';
import { AlertStateEnum } from '../models/alert-state.enum';
import { AlertStatusEnum } from '../models/alert-status.enum';
import { GenericAlertTypeEnum } from '../models/generic-alert-type.enum';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { AlertDelegation } from '../models/alert-delegation';

@Injectable()
export class AlertsService extends BaseHttpService {
  private isGlobal: boolean;
  filter: BehaviorSubject<AlertFilter> = new BehaviorSubject<AlertFilter>(new AlertFilter());
  alertType: string = 'all';
  readOnly: boolean;
  revisionId: number;
  entityId: number;
  isReadOnlyAccessRights: boolean;

  constructor(
    private httpClient: HttpClient,
    private auditsService: AuditsService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translate?: TranslateService,
  ) {
    super('');
  }

  getAlertTableColumns = () => {
    let tableColumns = TableConfig.getAlertsTableColumns(this.translate);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.ALERT,
      tableColumns,
    );
  };

  public getAlertParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/alerts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  setFields(data: any) {
    console.log(data);
    this.isGlobal = data.isGlobal;
    this.readOnly = data.readOnly;
    this.revisionId = data.revisionId;
    this.isReadOnlyAccessRights = data?.isReadOnlyAccessRights;
    if (data.isDealRBAC) {
      this.entityId = data.company.id;
    } else {
      this.entityId = data.id;
    }
    let filter = new AlertFilter();
    if (!isNil(data.relatedTo)) filter.relatedTo.push(data.relatedTo);
    this.filter.next(filter);
  }

  loadAlertPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/alerts/page`;
    let currentFilter = this.filter.getValue();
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
    params.alertType = this.alertType;
    options.params = params;
    options.withCredentials = true;
    if (!this.readOnly || this.isReadOnlyAccessRights) {
      return this.httpClient.post<any[]>(uri, currentFilter, options);
    }
    return this.auditsService.getAlertListByEntityAtSpecificRevision(this.entityId, this.revisionId);
  };

  public saveAlert(data: any, alert: Alert): Observable<any> {
    if (isNil(data.deal)) {
      return this.savePortfolioAlert(alert);
    }
    return this.saveCompanyAlert(data.deal.id, alert);
  }

  public saveCompanyAlert(id: number, alert: Alert): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/alerts/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, alert, options);
  }

  public savePortfolioAlert(alert: Alert): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/alerts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, alert, options);
  }

  public deleteAlert(id: number): Observable<{}> {
    let uri = `${this.baseResourceURI}/portfolios/alerts/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri + id, options);
  }

  public getPortfolioAlerts(
    page: number = null,
    itemPerPage: number = null,
    displayAlertsParam: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/alerts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    if (displayAlertsParam !== null) {
      params.displayAlertsParam = displayAlertsParam;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public checkCompanyFundCombination(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/validation/fund/${fundId}/company/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getAlertFilterParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/alerts/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getFilteredAlerts(page: PageRequest, filter: AlertFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/alerts/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page.pageSize !== null) {
      params.itemsPerPage = page.pageSize;
    }
    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    options.params = params;
    return this.httpClient.post<any>(uri, filter, options);
  }

  public searchCompanies(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public getEventAlerts(start: string, end: string): Observable<any> {
    let uri = `${this.baseResourceURI}/alerts/event/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.startDate = start;
    params.endDate = end;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  getAllNotifications(state: AlertStateEnum, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/alert-notifications`;
    let options = { ...this.options };
    let params: any = {};
    if (state != null) {
      params.state = state;
    }
    if (page != null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getNotificationDetails(taskId: number, genericType: GenericAlertTypeEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/alert-notifications/details/${taskId}`;
    let options = { ...this.options };
    let params: any = {};
    if (genericType != null) {
      params.genericType = genericType;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  markAsReadAndSeen(notificationId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/alert-notifications/mark-as-read-and-seen/${notificationId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, options);
  }

  modifyNotificationStatus(notificationId: number, status: AlertStatusEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/alert-notifications/status/${notificationId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (status != null) {
      params.status = status;
    }
    options.params = params;
    return this.httpClient.post(uri, null, options);
  }

  public modifyNotificationState(notificationId: number, state: AlertStateEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/alert-notifications/state/${notificationId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (state != null) {
      params.state = state;
    }
    options.params = params;
    return this.httpClient.post<any>(uri, null, options);
  }

  public getUsersFundsTeamDealsTeam = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/users-funds-teams-deals-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  getAlertPermissionLevel(id: number): any {
    let uri = `${this.baseResourceURI}/alerts/permission/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  delegateAlert(alertDelegation: AlertDelegation) {
    let uri = `${this.baseResourceURI}/alerts/delegate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, alertDelegation, options);
  }
}
