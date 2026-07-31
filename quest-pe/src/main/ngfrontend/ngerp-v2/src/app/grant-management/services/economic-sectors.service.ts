import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { EconomicSectors } from '../models/EconomicSectors';

@Injectable({
  providedIn: 'root',
})
export class EconomicSectorsService extends BaseHttpService {
  uri = `${this.baseResourceURI}/grant/grants/economic-sectors`;

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  public getEconomicSectorsById(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<EconomicSectors>>(`${this.uri}/${id}`, options);
  }
}
