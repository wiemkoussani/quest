import { Observable } from 'rxjs';

export interface ApiConfigServiceInterface {
  authorizeGoogleDrive(configuration): Observable<any>;
  getDocumentsOptionsPerConfiguration(calendarConfiguration: any, calendarAPIProvider): Observable<any>;
  downloadDocumentsFromDrive(selectFilesToDownload): Observable<any>;
}
