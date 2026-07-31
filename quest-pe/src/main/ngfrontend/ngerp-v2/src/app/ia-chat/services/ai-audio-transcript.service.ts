import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AiAudioTranscriptService extends BaseHttpService {
  uri = `${this.baseResourceURI}/ai/speech`;

  constructor(private httpClient: HttpClient) {
    super('');
  }

  transcribeAudio(audioBlob: Blob, language?: string): Observable<string> {
    const url = `${this.uri}/transcribe`;
    const formData = new FormData();
    const file = new File([audioBlob], 'recording.webm', { type: 'audio/webm' });
    formData.append('audio', file);

    // formData.append('audio', audioBlob, 'recording.webm');

    let params = new HttpParams();
    if (language) {
      params = params.set('language', language);
    }

    return this.httpClient.post(url, formData, {
      params,
      responseType: 'text',
    });
  }
}
