import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { PageQuery } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class OtherCompanyService extends BaseHttpService {
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);

  constructor(private http: HttpClient) {
    super('');
  }

  public loadOtherCompanies = (pageRequested: PageQuery): Observable<any> => {
    return null;
  };
}
