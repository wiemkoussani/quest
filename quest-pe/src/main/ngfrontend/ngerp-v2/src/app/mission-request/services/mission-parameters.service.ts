import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';

@Injectable()
export class MissionParametersService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getTransportReservationType(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/transport-reservation-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getOtherReservationType(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/other-reservation-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getTimePreference(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/time-preferences`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getClassPreference(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/class-preferences`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getBudgetCategories(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/budget-categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getPaymentMethods(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/payment-methods`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getReservationStatusList(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/missions/reservation-status`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
