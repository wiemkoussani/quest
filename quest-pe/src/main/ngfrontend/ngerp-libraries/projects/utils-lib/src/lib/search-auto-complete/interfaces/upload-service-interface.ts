import { Observable } from 'rxjs';
import { HttpEvent } from '@angular/common/http';

export interface UploadServiceInterface {
  downloadFile(fileId): Observable<any>;
  uploadFile(file, isPrivate?: boolean): Observable<HttpEvent<{}>>;
}
