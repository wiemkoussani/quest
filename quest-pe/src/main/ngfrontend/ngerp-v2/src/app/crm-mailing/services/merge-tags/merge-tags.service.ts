import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { MergeTags } from '../../models/mergeTags';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class MergeTagsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getMergeTags(): Observable<MergeTags[]> {
    let uri = `${this.baseResourceURI}/mail-merge-tags`;
    return this.http.get<MergeTags[]>(uri, { withCredentials: true });
  }

  addMergeTags(templateId: number, contactId: number): Observable<string[]> {
    let uri = `${this.baseResourceURI}/mail-merge-tags/`;
    return this.http.post<string[]>(uri + templateId, contactId, {
      withCredentials: true,
    });
  }
}
