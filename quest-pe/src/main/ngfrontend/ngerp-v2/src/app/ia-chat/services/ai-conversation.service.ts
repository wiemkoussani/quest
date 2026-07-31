import { Injectable, NgZone } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { EventSourceService } from './event-source.service';
import { finalize, Observable, of } from 'rxjs';
import { AIConversation } from '../../../../../ngerp-libraries/projects/models-lib/src/lib/chatbot/ai-conversation';
import { MessageDto } from '../models/MessageDto';
import { FormattedContent } from '../models/FormattedContent';

@Injectable({
  providedIn: 'root',
})
export class AiConversationService extends BaseHttpService {
  private readonly uri = `${this.baseResourceURI}/ai/chatbot`;

  constructor(private httpClient: HttpClient, private eventSourceService: EventSourceService, private zone: NgZone) {
    super('');
  }

  createSelectModeConversation(): Observable<number> {
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    const url = `${this.uri}/select`;
    return this.httpClient.post<number>(url, null, options);
  }

  createAllModeConversation(): Observable<number> {
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    const url = `${this.uri}/all`;
    return this.httpClient.post<number>(url, null, options);
  }

  createUploadModeConversation(documentId: number): Observable<number> {
    const formData = new FormData();
    // formData.append('file', file);
    formData.append('documentId', documentId.toString());

    const url = `${this.uri}/upload`;

    return this.httpClient.post<number>(url, formData, {
      withCredentials: true,
    });
  }

  createAgentModeConversation(): Observable<number> {
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    const url = `${this.uri}/agent`;
    return this.httpClient.post<number>(url, null, options);
  }

  getRagConversations(): Observable<any> {
    const url = `${this.uri}/rag`;
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };

    return this.httpClient.get<number>(url, options);
  }

  getAgentConversations(): Observable<any> {
    const url = `${this.uri}/agent`;
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };

    return this.httpClient.get<number>(url, options);
  }

  getConversation(conversationId: number): Observable<any> {
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    return this.httpClient.get<number>(`${this.uri}/${conversationId}`, options);
  }

  editConversationName(conversationId: number, newName: string): Observable<AIConversation> {
    const url = `${this.uri}/${conversationId}/name`;
    const params = { newName };
    const options = {
      params,
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    return this.httpClient.put<AIConversation>(url, null, options);
  }

  updateMessage(messageId: number, content: string): Observable<any> {
    const url = `${this.uri}/messages/${messageId}`;
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    return this.httpClient.put<any>(url, { content }, options);
  }

  deleteConversationById(conversationId: number): Observable<void> {
    const url = `${this.uri}/${conversationId}`;
    return this.httpClient.delete<void>(url);
  }
  async streamMessage(documentIds: number[], message: MessageDto, onChunk: (chunk: string) => void) {
    // Build query parameters for documentIds
    const params = new URLSearchParams();
    documentIds.forEach((id) => params.append('documentIds', id.toString()));
    const url = `${this.uri}/messages?${params.toString()}`;

    // Make POST request
    const response = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'text/event-stream' },
      body: JSON.stringify(message),
    });

    // Check for non-2xx responses
    if (!response.ok) {
      throw new Error(`AI service returned ${response.status}: ${response.statusText}`);
    }

    if (!response.body) return;

    const reader = response.body.getReader();
    const decoder = new TextDecoder('utf-8');

    try {
      while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        if (value) {
          try {
            // Decode bytes to string using UTF-8
            const chunk = decoder.decode(value, { stream: true });
            // Clean SSE prefix if any
            const cleanedChunk = chunk.replace(/^data:\s*/gm, '').trim();
            if (cleanedChunk) {
              onChunk(cleanedChunk);
            }
          } catch (decodeError) {
            console.error('Error decoding streaming chunk:', decodeError);
            onChunk('Error decoding response...');
            break; // stop reading further
          }
        }
      }
    } catch (streamError) {
      console.error('Error reading streaming response:', streamError);
      onChunk('An error occurred while processing your request.');
    } finally {
      reader.releaseLock();
    }
  }
  async askAssistant(message: MessageDto): Promise<FormattedContent> {
    console.log('[askAssistant] Sending message:', message);

    const response = await fetch(`${this.uri}/assistant`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(message),
      credentials: 'include'
    });

    console.log('[askAssistant] Response status:', response.status);

    if (!response.ok) {
      console.error('[askAssistant] Request failed:', response.status, response.statusText);
      throw new Error(`AI service returned ${response.status}`);
    }

    const json = await response.text();
    console.log('[askAssistant] Raw response:', json);

    try {
      const parsed = JSON.parse(json) as FormattedContent;
      console.log('[askAssistant] Parsed FormattedContent sections:', parsed.sections?.length);
      return parsed;
    } catch (e) {
      console.error('[askAssistant] JSON parse failed:', e);
      console.error('[askAssistant] Raw text was:', json);
      throw e;
    }
  }
}
