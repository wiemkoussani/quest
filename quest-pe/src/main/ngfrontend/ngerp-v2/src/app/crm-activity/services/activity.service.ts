import { TranslateService } from '@ngx-translate/core';
import { TableConfig } from './../crm-activity.config';
import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ResultWrapper } from '../../utils/models/result-wrapper.model';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Observable, noop, BehaviorSubject, Subject } from 'rxjs';
import { Activity, ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { ActivityFilter } from 'src/app/crm-activity/models/activity-filter';
import { isNil } from 'lodash';
import { ActivityFilterDto } from '../models/activity-filter-dto';
import { AuditsService } from '../../utils/services/audits.service';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class ActivityService extends BaseHttpService {
  entityId;
  revisionId;
  readOnly;
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  applyAccessRights: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);

  getFundRaisingActivitiesPage(arg0: number, nbOfRows: number) {
    throw new Error('Method not implemented.');
  }

  displayActivitiesParam: string;
  filter: BehaviorSubject<ActivityFilter | null> = new BehaviorSubject<ActivityFilter | null>(new ActivityFilter());
  activityFilter: BehaviorSubject<ActivityFilterDto | null> = new BehaviorSubject<ActivityFilterDto | null>(
    new ActivityFilterDto(),
  );
  companyId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  fundId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);

  constructor(
    private http: HttpClient,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private toggle: FeatureToggleService,
    private translate: TranslateService,
    private auditsService: AuditsService,
  ) {
    super('');
  }

  getFundRaisingActivityTableColumns = () => {
    let tableColumns = TableConfig.getFundRaisingActivityTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.FUNDRAISING_ACTIVITIES,
      tableColumns,
    );
  };

  getActivityTableColumns = () => {
    let tableColumns = TableConfig.getActivityTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.CONTACT_ACTIVITY,
      tableColumns,
    );
  };

  public getActivityType(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/activity-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  loadActivities = (pageRequested: PageQuery): Observable<any> => {
    if (this.readOnly) {
      return this.auditsService.getEntityActivitiesAtSpecificRevision(this.entityId, this.revisionId);
    }
    let uri = `${this.baseResourceURI}/activities/page`;
    let options = { ...this.options };
    let params: any = {};
    let companyId = this.companyId.getValue();
    let fundId = this.fundId.getValue();
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();

    if (this.displayActivitiesParam != null) {
      params.displayActivitiesParam = this.displayActivitiesParam;
    }

    if (companyId != null) {
      params.companyId = companyId;
    }

    if (fundId != null) {
      params.fundId = fundId;
    }

    if (!isNil(this.ruleId.getValue())) {
      params.ruleId = this.ruleId.getValue();
    } else {
      params.ruleId = -1;
    }

    if (!isNil(this.applyAccessRights.getValue())) {
      params.applyAccessRights = this.applyAccessRights.getValue();
    }

    options.params = params;
    options.withCredentials = true;
    console.log('activityfilter==>', this.activityFilter.getValue());
    return this.http.post<ResultWrapper<Activity>>(uri, this.activityFilter.getValue(), options);
  };

  public saveActivity(activity) {
    // activity.introducedDate=activity.introducedDate.getTime();
    let uri = `${this.baseResourceURI}/activities`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Activity>>(uri, activity, options);
  }

  public removeActivity = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/activities/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    let formdata: FormData = new FormData();
    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  public loadFundRaisingActivitiesPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/activities/fund-raising/page`;
    let currentFilter = this.filter.getValue();
    if (this.readOnly) {
      return this.auditsService.getFundRaisingActivitiesAtSpecificRevision(this.entityId, this.revisionId);
    }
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

  public getFilteredFundRaisingActivitiesPage(
    filter: ActivityFilter,
    page: number,
    itemPerPage: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/fund-raising/filter`;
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

  /* public deleteFundRaisingActivity(id: number): Observable<any> {
      let uri = this.baseResourceURI + '/activities/';
      let options = { ...this.options };
      options.withCredentials = true;
      return this.http.delete<Observable<any>>(uri + id, options);
    } */

  public getFundRaisingActivitiesPageByFundId(id: number, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/fund-raising/`;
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
    return this.http.get<Observable<any>>(uri + id, options);
  }

  getActivitiesByInvestorId(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/activities/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }

    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  getFRActivitiesByInvestorId(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/activities/fund-raising/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }

    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  public getActivitiesByDeal(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/companies/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }

  public getActivitiesOfParticipant(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/participants`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, id, options);
  }

  public getActivityTypes(): Observable<any> {
    let uri = `${this.baseResourceURI}/activities-search/types`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getActivitiesByContactAndType(id: number, type: string, filter: string): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/participants/type/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.type = type;
    params.filter = filter;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getlastActivityDate(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/last-date/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFirstActivityDate(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/first-date/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getlastActivityDateAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/revisions/last-date/${id}/${revisionId}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFirstActivityDateAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/revisions/first-date/${id}/${revisionId}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getMostUsedType(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/most-used-type/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getMostUsedTypeAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    console.log('//////////////////////////////////////');

    let uri = `${this.baseResourceURI}/activities/revisions/most-used-type/${id}//${revisionId}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getActivitiesOfMission(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/missions/activities/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getlastActivityDateByMission(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/lastActivityDateByMission/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getMostUsedTypeByMission(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/mostUsedActivityTypeByMission/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getActivitiesPageByFundId(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/funds/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }

    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  getActivityPermissionLevel(id: number) {
    let uri = `${this.baseResourceURI}/activities/permission/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
