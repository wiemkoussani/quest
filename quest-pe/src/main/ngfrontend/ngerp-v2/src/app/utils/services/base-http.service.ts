import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { AppConstants } from 'utils-lib';

@Injectable()
export abstract class BaseHttpService {
  private baseUrl: string;
  private headers: HttpHeaders;
  protected options: any;
  protected baseResourceURI: string;
  protected integrationBaseResourceURI: string;

  constructor(baseResourceUri: string) {
    this.baseUrl = AppConstants.BASE_URL;
    this.integrationBaseResourceURI = AppConstants.INTEGRATION_BASE_URL;
    let headersObj = new HttpHeaders({});
    headersObj = headersObj.set('Content-Type', 'application/json');
    headersObj = headersObj.set('Accept', 'application/json');
    // headersObj = headersObj.set('Authorization' , 'Basic ' + btoa('africinvest:africinvest@2019'));
    this.headers = headersObj;
    let optionsObj = { headers: headersObj };
    this.options = optionsObj;
    this.baseResourceURI = this.baseUrl + baseResourceUri;
  }
}
