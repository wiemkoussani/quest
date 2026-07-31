import { Injectable, NgZone } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { EventSourceService } from './event-source.service';

@Injectable({
  providedIn: 'root',
})
export class DocumentUploadService extends BaseHttpService {
  private readonly uri = `${this.baseResourceURI}`;

  constructor(private httpClient: HttpClient, private eventSourceService: EventSourceService, private zone: NgZone) {
    super('');
  }

  uploadDocuments(isAsync: boolean, isPrivate: boolean, files: File[]): Observable<any> {
    if (!files || files.length === 0) {
      return throwError(() => new Error('No files provided'));
    }
    const formData = new FormData();
    files.forEach((file) => {
      formData.append('files', file, file.name);
    });
    const url = `${this.uri}/files/upload/${isPrivate}?isAsync=${isAsync}`;
    return this.httpClient.post(url, formData).pipe(
      map((response) => {
        console.log('Upload completed successfully:', response);
        return response;
      }),
      catchError(this.handleError),
    );
  }

  private handleError(error: HttpErrorResponse) {
    console.error('Upload error:', error);
    if (error.status === 406) {
      return throwError('Invalid file type or upload error');
    }
    return throwError(error.message || 'An unexpected error occurred');
  }
}
