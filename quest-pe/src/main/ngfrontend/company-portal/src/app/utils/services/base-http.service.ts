import { Injectable } from '@angular/core';
import { HttpHeaders } from '@angular/common/http';
import { AppConstants } from '../config/AppConstants';

@Injectable()
export abstract class BaseHttpService {
  private baseUrl: string;
  protected baseErpUrl: string;
  private headers: HttpHeaders;
  protected options: any;
  protected baseResourceURI: string;

  constructor(baseResourceUri: string) {
    this.baseUrl = AppConstants.BASE_URL;
    this.baseErpUrl = AppConstants.BASE_ERP_URL;
    let headersObj = new HttpHeaders({});
    headersObj = headersObj.set('Content-Type', 'application/json');
    headersObj = headersObj.set('Accept', 'application/json');
    this.headers = headersObj;
    let optionsObj = { headers: headersObj };
    this.options = optionsObj;
    this.baseResourceURI = this.baseUrl + baseResourceUri;
  }
}
