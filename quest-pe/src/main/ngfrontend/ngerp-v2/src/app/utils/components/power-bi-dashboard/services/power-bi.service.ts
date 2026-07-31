import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { BaseHttpService } from '../../../services/base-http.service';

export interface EmbedTokenResponse {
  token: string;
  embedUrl: string;
  reportId: string;
}

@Injectable({
  providedIn: 'root',
})
export class PowerBiService extends BaseHttpService {
  host = `${this.baseResourceURI}/powerBi`;
  constructor(private http: HttpClient) {
    super('');
  }
  getConfig(): Observable<any> {
    return this.http.get<any>(`${this.host}/getembedinfo`).pipe(catchError(this.handleError));
  }
  private handleError(errorResponse: HttpErrorResponse): Observable<any> {
    console.error('An error occurred', errorResponse);
    return throwError(errorResponse.error);
  }
  configurePowerBiApi(powerBiCredentials: any): Observable<any> {
    let uri = this.host + `/config`;
    let options = {...this.options};
    options.withCredentials = true;
    return this.http.post(uri, powerBiCredentials, options);
  }

  getEmbedToken(): Observable<EmbedTokenResponse> {
    return this.http.get<EmbedTokenResponse>(`${this.host}/embed-token`, {
      params: { rls: 'true' }
    }).pipe(catchError(this.handleError));
  }

  getIframeUrl(): Observable<{ iframeUrl: string }> {
    return this.http.get<{ iframeUrl: string }>(`${this.host}/iframe-url`).pipe(catchError(this.handleError));
  }

  getSdkConfig(): Observable<{ tenantId: string; clientId: string; workspaceId: string; reportId: string }> {
    return this.http.get<any>(`${this.host}/config`).pipe(catchError(this.handleError));
  }

  saveIframeUrl(iframeUrl: string): Observable<any> {
    let options = {...this.options};
    options.withCredentials = true;
    return this.http.post(`${this.host}/iframe-url`, { iframeUrl }, options);
  }
}
