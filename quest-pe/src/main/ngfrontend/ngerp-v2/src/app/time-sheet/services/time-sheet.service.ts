import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MONTHS } from '../models/time-sheet.config';
import { ReportingCategoriesEnum } from '../models/reporting-enum';

@Injectable()
export class TimeSheetService extends BaseHttpService {
  collaborator_id: number = 0;
  constructor(private http: HttpClient) {
    super('');
  }

  getWorkCategories(): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  getDailyTimeSheetList(date: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/daily`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.month = MONTHS[date.getMonth()];
    params.year = date.getFullYear();
    params.collaborator_id = this.collaborator_id;
    options.params = params;
    return this.http.get(uri, options);
  }

  getMonthlyTimeSheet(date: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/monthly`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.month = MONTHS[date.getMonth()];
    params.year = date.getFullYear();
    params.collaborator_id = this.collaborator_id;
    options.params = params;
    return this.http.get(uri, options);
  }

  getAnnualTimeSheet(year: number): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/annual`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.year = year;
    params.collaborator_id = this.collaborator_id;
    options.params = params;
    return this.http.get(uri, options);
  }

  saveDailyTimeSheetList(dailyTimeSheetList: any[]): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/daily`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, dailyTimeSheetList, options);
  }

  saveMonthlyTimeSheet(monthlyTimeSheet: any): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/monthly`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, monthlyTimeSheet, options);
  }

  saveAnnualTimeSheet(annualTimeSheet: any): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/annual`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, annualTimeSheet, options);
  }

  getTotalActivityBreakDown = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/timesheet-reporting/monthly-breakdown/other-activity`;
    let options = { ...this.options };
    options.withCredentials = true;
    let filter = { months: [], collaboratorList: [], positions: [] };
    return this.http.post(uri, filter, options);
  };

  getStackedColumnChartData(reportingCategory: number, filter): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet-reporting/monthly-breakdown/`;
    if (reportingCategory == ReportingCategoriesEnum.ACTIVITY) uri += 'total-activity';
    else if (reportingCategory == ReportingCategoriesEnum.OTHER_ACTIVITIES) uri += 'other-activity';
    else if (reportingCategory == ReportingCategoriesEnum.ON_GOING) uri += 'ongoing';
    else if (reportingCategory == ReportingCategoriesEnum.EXISTING) uri += 'existing-portfolio';
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getTotalActivityMonthlyBreakDown(filter): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet-reporting/monthly-breakdown/activities`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getStackedColumnChartDataByCategory(categoryId: number, filter): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet-reporting/monthly-breakdown/activities/${categoryId}`;
    let options = { ...this.options };
    let params: any = {};
    params.categoryId = categoryId;
    options.params = params;
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getDealManagersDataByCategory(categoryId: number, filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/activities/positions/${categoryId}`;
    let options = { ...this.options };
    let params: any = {};
    params.categoryId = categoryId;
    options.params = params;
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getDealManagersDataTotalActivity(filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/activities/positions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getDealManagersData(reportingCategory: number, filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/`;
    if (reportingCategory == ReportingCategoriesEnum.ACTIVITY) uri += 'activities/positions';
    else if (reportingCategory == ReportingCategoriesEnum.OTHER_ACTIVITIES) uri += 'other-activities/positions';
    else if (reportingCategory == ReportingCategoriesEnum.ON_GOING) uri += 'ongoing/positions';
    else if (reportingCategory == ReportingCategoriesEnum.EXISTING) uri += 'existing-portfolio/positions';
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getAssociatesDataByCategory(categoryId: number, filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/activities/positions/${categoryId}`;
    let options = { ...this.options };
    let params: any = {};
    params.categoryId = categoryId;
    options.params = params;
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getAssociatesDataTotalActivity(filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/activities/positions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getAssociatesData(reportingCategory: number, filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/`;
    if (reportingCategory == ReportingCategoriesEnum.ACTIVITY) uri += 'TotalActivityByPosition';
    else if (reportingCategory == ReportingCategoriesEnum.OTHER_ACTIVITIES) uri += 'OtherActivitiesByPosition';
    else if (reportingCategory == ReportingCategoriesEnum.ON_GOING) uri += 'OngoingByPosition';
    else if (reportingCategory == ReportingCategoriesEnum.EXISTING) uri += 'ExistingPortfolioByPosition';
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getAllData(reportingCategory: number, filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/`;
    if (reportingCategory == ReportingCategoriesEnum.ACTIVITY) uri += 'TotalActivityByPosition';
    else if (reportingCategory == ReportingCategoriesEnum.OTHER_ACTIVITIES) uri += 'OtherActivitiesByPosition';
    else if (reportingCategory == ReportingCategoriesEnum.ON_GOING) uri += 'OngoingByPosition';
    else if (reportingCategory == ReportingCategoriesEnum.EXISTING) uri += 'ExistingPortfolioByPosition';
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getAllDataByCategory(categoryId: number, filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/activities/positions/${categoryId}`;
    let options = { ...this.options };
    let params: any = {};
    params.categoryId = categoryId;
    options.params = params;
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getAllDataTotalActivity(filter) {
    let uri = `${this.baseResourceURI}/timesheet-reporting/activities/positions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }

  getParameters() {
    let uri = `${this.baseResourceURI}/timesheet-reporting/parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  getTimeSheetToExport(startDate: string, endDate: string, collaborator_Id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/timesheet/daily/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.startDate = startDate;
    params.endDate = endDate;
    params.collaborator_id = collaborator_Id;
    options.params = params;
    return this.http.get(uri, options);
  }

  public getMaxHoursWorkingPerDay(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/timesheet-max-hours-working`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
