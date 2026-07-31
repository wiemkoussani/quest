import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { MailInfo } from '../../models/mailInfo';

@Injectable({
  providedIn: 'root',
})
export class MailSenderService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  sendEmail(mailinfo: any): Observable<MailInfo[]> {
    let uri = `${this.baseResourceURI}/mass-mail-sender`;
    return this.http.post<MailInfo[]>(uri, mailinfo, {
      withCredentials: true,
    });
  }
}
