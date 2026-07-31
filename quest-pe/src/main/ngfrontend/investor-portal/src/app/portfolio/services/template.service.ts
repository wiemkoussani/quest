import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class TemplateService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getDecimalParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/parameters/decimal-metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
}
