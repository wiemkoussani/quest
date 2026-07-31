import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { InfrastructureExpenses } from '../models/InfrastructureExpenses';
import { Observable } from 'rxjs';
import { RegionalDevelopmentGrant } from '../models/RegionalDevelopmentGrant';

@Injectable({
  providedIn: 'root',
})
export class InfrastructureExpensesService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  saveGrant(grant: RegionalDevelopmentGrant): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/infrastructure-expenses`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, grant, options);
  }

  public getGrantById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/infrastructure-expenses/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<RegionalDevelopmentGrant>>(uri + id, options);
  }

  updateGrant(grant: RegionalDevelopmentGrant): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/infrastructure-expenses/update-grant`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<any>(uri, grant, options);
  }
}
