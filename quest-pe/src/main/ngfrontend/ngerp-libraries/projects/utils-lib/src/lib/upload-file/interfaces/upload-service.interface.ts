import { HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface UploadServiceInterface {
  uploadFile(file, isPrivate?: boolean): Observable<HttpEvent<{}>>;
  downloadFile(fileId): Observable<any>;
  viewHistory(document?: any): any;
}
