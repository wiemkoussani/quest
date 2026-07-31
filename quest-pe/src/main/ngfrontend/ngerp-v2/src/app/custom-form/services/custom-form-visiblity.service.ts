import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { CustomForm, CustomFormVisibilityMap, ModuleScopeEnum, SubModuleScopeEnum } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class CustomFormVisibilityService extends BaseHttpService {
  constructor(private httpClient: HttpClient, private translateService: TranslateService) {
    super('');
  }
  private processStarted = false;
  private wait = true;
  private data;

  getUpdatedCustomFormVisibilityMapInstantly(scope: SubModuleScopeEnum, data): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/scope/${scope}/updated-visibility-map`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, data, options);
  }
  getUpdatedCustomFormVisibilityMapInstantlyByCustomTabViewId(customTabViewId: number, data): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/tab-view/${customTabViewId}/updated-visibility-map`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, data, options);
  }

  getUpdatedCustomFormVisibilityMap(scope: SubModuleScopeEnum, data, fn: (res) => any) {
    this.data = data;
    this.wait = true;
    if (!this.processStarted) {
      this.processStarted = true;
      this.getVisibilityConfig(scope, fn);
    }
  }

  getUpdatedCustomFormVisibilityMapBuCustomTabViewId(customTabViewId: number, data, fn: (res) => any) {
    this.data = data;
    this.wait = true;
    if (!this.processStarted) {
      this.processStarted = true;
      this.getVisibilityConfigBuCustomTabViewId(customTabViewId, fn);
    }
  }

  getVisibilityConfig(scope: SubModuleScopeEnum, fn: (res) => any) {
    if (this.wait) {
      this.wait = false;
      setTimeout(() => {
        this.getVisibilityConfig(scope, fn);
      }, 250);
    } else {
      this.processStarted = false;
      this.getUpdatedCustomFormVisibilityMapInstantly(scope, this.data).subscribe(fn);
    }
  }

  getVisibilityConfigBuCustomTabViewId(customTabViewId: number, fn: (res) => any) {
    if (this.wait) {
      this.wait = false;
      setTimeout(() => {
        this.getVisibilityConfigBuCustomTabViewId(customTabViewId, fn);
      }, 250);
    } else {
      this.processStarted = false;
      this.getUpdatedCustomFormVisibilityMapInstantlyByCustomTabViewId(customTabViewId, this.data).subscribe(fn);
    }
  }
}
