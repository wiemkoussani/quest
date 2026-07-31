import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from './base-http.service';
import { PermissionService } from './permission.service';
import { NotificationService } from './notification.service';
import { TranslateService } from '@ngx-translate/core';
import { TableConfig } from 'src/app/crm-contact/crm-contacts.config';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class ParametersService extends BaseHttpService {
  constructor(
    private httpClient: HttpClient,
    private permissionService: PermissionService,
    private notificationService: NotificationService,
    private translate: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  // getRegionSectorData(): Observable<any> {
  //     let uri = this.baseResourceURI + '/parameters/deals/filter';
  //     let options = {...this.options};
  //     options.withCredentials = true;
  //     return this.httpClient.get<any>(uri, options);
  // }

  getCoInvestmentParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/coInvestor`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getUserConfiguration(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/configuration`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  // getCompanyParameters(): Observable<any> {
  //     let uri = this.baseResourceURI + '/parameters/company';
  //     let options = {...this.options};
  //     options.withCredentials = true;
  //     return this.httpClient.get<any>(uri, options);
  // }

  checkForUpdates(date: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/configurations/updated-after/${date.getTime()}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  async setUserConfiguration() {
    await this.getUserConfiguration()
      .toPromise()
      .then((res) => {
        this.permissionService.operations = res.operations;
        this.permissionService.committeeOperations = res.committeeOperations;
        this.permissionService.metricOperations = res.metricOperations;
        this.notificationService.size = res.notifications.size;
        this.notificationService.notificationList = res.notifications.partialNotifications;
        this.notificationService.tasksSize = res.tasksSize;
        this.notificationService.user = res.user;
        if (res.user.language === 'French') {
          localStorage.setItem('lang', 'fr');
        } else {
          localStorage.setItem('lang', 'en');
        }
      });
  }
}
