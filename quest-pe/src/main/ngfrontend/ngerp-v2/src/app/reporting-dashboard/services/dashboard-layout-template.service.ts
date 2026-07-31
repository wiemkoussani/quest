import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { AppConstants } from 'utils-lib';
import { DashboardLayoutTemplate } from '../models/dashboard-layout-template';

@Injectable({
  providedIn: 'root',
})
export class DashboardLayoutTemplateService extends BaseHttpService {
  private getDashboardLayoutTemplatesUrl = `${AppConstants.BASE_URL}/dashboard-layout/all`;

  constructor(private http: HttpClient) {
    super('');
  }

  getDashboardLayoutTemplates(): Observable<DashboardLayoutTemplate[]> {
    let options = { ...this.options };
    return this.http.get(this.getDashboardLayoutTemplatesUrl, options).pipe(catchError(this.handleError));
  }

  handleError(errorResponse: HttpErrorResponse): Observable<any> {
    return throwError(errorResponse.error);
  }
}
