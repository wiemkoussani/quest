import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { MassMailInfo } from '../../models/massMailInfo';
import { Observable } from 'rxjs';
import { MailJob } from '../../models/mailJob';

@Injectable({
  providedIn: 'root',
})
export class MailJobService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getMassMailInfoByJob(id: number): Observable<MassMailInfo[]> {
    let uri = `${this.baseResourceURI}/mass-mail-display/jobs/`;
    return this.http.get<MassMailInfo[]>(uri + id, { withCredentials: true });
  }

  getMailJobById(id: number): Observable<MailJob> {
    let uri = `${this.baseResourceURI}/mail-jobs/`;
    return this.http.get<MailJob>(uri + id, { withCredentials: true });
  }

  getAllMailJobs(): Observable<MailJob[]> {
    let uri = `${this.baseResourceURI}/mail-jobs/all`;
    return this.http.get<MailJob[]>(uri, { withCredentials: true });
  }
}
