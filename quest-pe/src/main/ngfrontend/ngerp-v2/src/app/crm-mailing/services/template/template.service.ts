import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Template } from '../../models/template';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class TemplateService extends BaseHttpService {
  table: Template[] = [];

  constructor(private http: HttpClient) {
    super('');
  }

  getTemplatesNotGalleryByType(type: string): Observable<Template[]> {
    let uri = `${this.baseResourceURI}/mail-templates/not-from-gallery/${type}`;
    return this.http.get<Template[]>(uri, { withCredentials: true });
  }

  getTemplatesFromGalleryByType(type: string): Observable<Template[]> {
    let uri = `${this.baseResourceURI}/mail-templates/from-gallery/${type}`;
    return this.http.get<Template[]>(uri, { withCredentials: true });
  }

  getTemplate(id: number) {
    let uri = `${this.baseResourceURI}/mail-templates/`;
    return this.http.get<Template>(uri + id, { withCredentials: true });
  }

  createOrUpdateTemplate(template: Template): Observable<Template[]> {
    let uri = `${this.baseResourceURI}/mail-templates`;
    return this.http.post<Template[]>(uri, template, { withCredentials: true });
  }

  OnDeleteTemplate(id: number): Observable<Template[]> {
    let uri = `${this.baseResourceURI}/mail-templates/`;
    return this.http.delete<Template[]>(uri + id, { withCredentials: true });
  }

  updateTemplate(template: Template, id: any): Observable<Template[]> {
    let uri = `${this.baseResourceURI}/mail-templates/`;
    return this.http.put<Template[]>(uri + id, template, {
      withCredentials: true,
    });
  }

  loadTemplatesFromApi() {
    let uri = `${this.baseResourceURI}/mail-templates/unlayer/`;
    return this.http.get<Template[]>(uri, { withCredentials: true });
  }

  importTemplateFromJson(template: Template) {
    let uri = `${this.baseResourceURI}/mail-templates/json`;
    return this.http.post<Template[]>(uri, template, { withCredentials: true });
  }
}
