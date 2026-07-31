import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class PermissionService extends BaseHttpService {
  public operations: any[];
  public committeeOperations: any[];
  public metricOperations: any[];

  constructor(private httpClient: HttpClient) {
    super('/roles');
    this.operations = [];
    this.committeeOperations = [];
    this.metricOperations = [];
  }

  public async setRoles() {
    await this.getCurrentOperations()
      .toPromise()
      .then((res) => {
        this.operations = [...res];
      });
    await this.getCurrentCommitteeOperations()
      .toPromise()
      .then((res) => {
        console.log('set committee operations==>', res);
        this.committeeOperations = [...res];
      });
  }

  public getCurrentOperations(): Observable<any> {
    let uri = `${this.baseResourceURI}/current`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCurrentCommitteeOperations(): Observable<any> {
    let uri = `${this.baseResourceURI}/operations/committees/current`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public hasPermission(operation: string): boolean {
    let hasPermission: boolean = false;
    this.operations.filter((role) => role.operation == operation).map((result) => (hasPermission = true));
    return hasPermission;
  }

  public hasMetricPermission(metricCategory: string): boolean {
    return this.metricOperations.some((metricOperation) => metricOperation.metricCategory.value === metricCategory);
  }
}
