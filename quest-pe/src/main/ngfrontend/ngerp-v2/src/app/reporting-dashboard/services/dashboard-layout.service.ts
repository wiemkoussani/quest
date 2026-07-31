import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { DashboardLayoutIdName } from '../models/dashboard-layout-id-name';
import { DashboardLayout } from '../models/dashboard-layout';
import { AppConstants } from 'utils-lib';
import { SelectedFilter } from '../models/SelectedFilter';

@Injectable({
  providedIn: 'root',
})
export class DashboardLayoutService extends BaseHttpService {
  private getDashboardsLayoutListUrl = `${AppConstants.BASE_URL}/dashboard-layout/all`;
  private getDashboardsLayoutIdNameListUrl = `${AppConstants.BASE_URL}/dashboard-layout/all/id-name`;
  private getDashboardLayoutByIdUrl = `${AppConstants.BASE_URL}/dashboard-layouts`;
  private getSelectedFilterByIdUrl = `${AppConstants.BASE_URL}/dashboard-layouts/filter`;
  private saveDashboardLayoutUrl = `${AppConstants.BASE_URL}/dashboard-layouts`;
  private deleteDashboardLayoutUrl = `${AppConstants.BASE_URL}/dashboard-layouts`;
  private getDashboardPdfUrl = `${AppConstants.BASE_URL}/dashboard-layouts/pdf`;
  private getOfficeByIdUrl = `${AppConstants.BASE_URL}/parameters/office`;
  private getAfricinvestByUrl = `${AppConstants.BASE_URL}/africinvest-entities`;
  private getAllStatusNamesUrl = `${AppConstants.BASE_URL}/workflow/statusNames`;
  private getAllInvestementRangesUrl = `${AppConstants.BASE_URL}/deals/investementRanges`;
  private getMapChartUrl = `${AppConstants.BASE_URL}/reporting/country-stats`;
  private getOverallMericsUrl = `${AppConstants.BASE_URL}/reporting/filter/metrics`;

  constructor(private http: HttpClient) {
    super('');
  }

  getDashboardsLayoutList(): Observable<DashboardLayout[]> {
    let uri = `${this.baseResourceURI}/dashboard-layouts/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options).pipe(catchError(this.handleError));
  }

  getCssFileContent(cssFileUrl: string): Observable<DashboardLayout[]> {
    return this.http.get(cssFileUrl, { responseType: 'text' as 'json' }).pipe(catchError(this.handleError));
  }

  getDashboardsLayoutIdNameList(): Observable<DashboardLayoutIdName[]> {
    return this.http.get(this.getDashboardsLayoutIdNameListUrl).pipe(catchError(this.handleError));
  }

  getDashboardLayoutById(id: number): Observable<DashboardLayout> {
    let options = { ...this.options };
    return this.http.get(`${this.getDashboardLayoutByIdUrl}/${id}`, options).pipe(catchError(this.handleError));
  }
  getSelectedFilterById(id: number): Observable<SelectedFilter> {
    let options = { ...this.options };
    return this.http.get(`${this.getSelectedFilterByIdUrl}/${id}`, options).pipe(catchError(this.handleError));
  }
  saveDashboardLayout(dashboardLayout: DashboardLayout): Observable<DashboardLayout> {
    let uri = `${this.baseResourceURI}/dashboard-layouts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, dashboardLayout, options).pipe(catchError(this.handleError));
  }
  updateDashboardLayout(dashboardLayout: DashboardLayout): Observable<DashboardLayout> {
    let uri = `${this.baseResourceURI}/dashboard-layouts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put(uri, dashboardLayout, options).pipe(catchError(this.handleError));
  }
  deleteDashboardLayout(dashboardLayoutId: number): Observable<boolean> {
    let options = { ...this.options };

    return this.http
      .delete(`${this.deleteDashboardLayoutUrl}/${dashboardLayoutId}`, options)
      .pipe(catchError(this.handleError));
  }
  getAllDealStatusNames(): Observable<string[]> {
    let options = { ...this.options };
    return this.http.get<Observable<string[]>>(this.getAllStatusNamesUrl, options).pipe(catchError(this.handleError));
  }
  getAllInvestementRanges(): Observable<string[]> {
    let options = { ...this.options };
    return this.http
      .get<Observable<string[]>>(this.getAllInvestementRangesUrl, options)
      .pipe(catchError(this.handleError));
  }

  getPdf(gridsterHtmlItems: String[]): Observable<Blob> {
    return this.http
      .post<Blob>(this.getDashboardPdfUrl, gridsterHtmlItems, { responseType: 'blob' as 'json' })
      .pipe(catchError(this.handleError));
  }

  setReportingData(): Observable<any> {
    let uri = `${this.baseResourceURI}/reporting/initialize-data`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, options);
  }

  getMapChartData(filter): Observable<any> {
    let uri = this.getMapChartUrl;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  getOverallMetrics(filter): Observable<any> {
    let uri = this.getOverallMericsUrl;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  handleError(errorResponse: HttpErrorResponse): Observable<any> {
    return throwError(errorResponse.error);
  }
}
