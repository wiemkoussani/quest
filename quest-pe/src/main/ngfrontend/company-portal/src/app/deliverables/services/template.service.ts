import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Template } from '../models/template';

@Injectable({
  providedIn: 'root',
})
export class TemplateService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public saveTemplate(templateReq: Template): Observable<any> {
    let uri = `${this.baseResourceURI}/templates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, templateReq, options);
  }
  public updateTemplate(templateId: number, template: Template): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/${templateId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, template, options);
  }
  public saveTemplateRepresentation(templateId: number, templateRepresentation: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/${templateId}/representation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, templateRepresentation, options);
  }
  public getLastTemplateInstanceByTemplateId(templateId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/instances/${templateId}/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getDecimalParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/parameters/decimal-metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
}
