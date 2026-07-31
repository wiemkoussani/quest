import { Observable } from 'rxjs';

export interface UploadServiceInterface {
  downloadFile(fileId): Observable<any>;
}
