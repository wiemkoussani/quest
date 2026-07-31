import { Injectable } from '@angular/core';
import { AppConstants } from '../config/AppConstants';
import { HttpHeaders } from '@angular/common/http';

@Injectable()
export abstract class BaseHttpService {
  private baseUrl: string;
  private headers: HttpHeaders;
  protected options: any;
  protected baseResourceURI: string;
  protected baseErpUrl: string;

  constructor(baseResourceUri: string) {
    this.baseUrl = AppConstants.BASE_URL;
    this.baseErpUrl = AppConstants.BASE_ERP_URL;
    let headersObj = new HttpHeaders({});
    headersObj = headersObj.set('Content-Type', 'application/json');
    headersObj = headersObj.set('Accept', 'application/json');
    //headersObj = headersObj.set('Authorization' , 'Basic ' + btoa('AfricInvest:africinvest@2017'));
    this.headers = headersObj;
    let optionsObj = { headers: headersObj };
    this.options = optionsObj;
    this.baseResourceURI = this.baseUrl + baseResourceUri;
  }
}
