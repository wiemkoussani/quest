import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class GrantOrderServiceService extends BaseHttpService {
  private formData: any = null;
  constructor(private httpClient: HttpClient) {
    super('');
  }
  setFormData(data: any) {
    this.formData = data;
  }

  getFormData() {
    return this.formData;
  }

  sendPdfToServer(
    pdfData: any,
    cssContent: any,
    id: number,
    benefitName: String,
    pdfname: String,
    rising: number,
    taskId: number,
  ): Observable<string> {
    let number;
    let uri = `${this.baseResourceURI}/grant/pdf/generate`;
    let object = {
      id,
      benefitName,
      pdfData,
      pdfStyle: cssContent,
      pdfName: pdfname,
      rising,
      taskId,
    };
    return this.httpClient.post(uri, object, { responseType: 'text' });
  }

  public getGrantOrderDocuments(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/order/documents/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
