import { Observable } from 'rxjs';

export interface ProcessInstanceServiceInterface {
  replaceFile(replacedDocumentId: number, recentDocumentsIdList): Observable<any>;
}
