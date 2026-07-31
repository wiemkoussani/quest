import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class WorkflowMondatoryFieldsService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public checkIfMondatoryFieldsFilled(dealId: number, requestedStatus: string) {
    let uri = `${this.baseResourceURI}/process/fields/${dealId}/validation?requestedStatus=${requestedStatus}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, {}, options);
  }

  public getFillingDealAndcompanyMondatryFieldsParameters() {
    let uri = `${this.baseResourceURI}/parameters/deals/fields-to-validate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getMondatoryFieldsNames(dealId: number) {
    let uri = `${this.baseResourceURI}/deals/fields-to-validate/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public saveMondatoryFields(mondatoryFields: any) {
    let uri = `${this.baseResourceURI}/deals/fields-to-validate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, mondatoryFields, options);
  }
}
