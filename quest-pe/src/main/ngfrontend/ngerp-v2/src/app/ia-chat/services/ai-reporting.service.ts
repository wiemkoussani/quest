import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';

export interface BackendReportSection {
  title: string;
  agentName: string;
  focus: string;
  subsections: string[] | null;
}

export interface BackendOutlineDto {
  title: string;
  sections: BackendReportSection[];
}

export interface OutlineEditRequest {
  prompt: string;
  currentOutline: BackendOutlineDto;
}

export type OutlineResponseKind = 'OUTLINE' | 'MESSAGE';

export interface BackendOutlineResponse {
  kind: OutlineResponseKind;
  outline: BackendOutlineDto | null;
  message: string | null;
  suggestions: string[] | null;
}

export interface GenerateReportRequest {
  outline: BackendOutlineDto;
  templateId: string;
  reportTitle: string;
  /** Original user subject, persisted alongside the report so the history card can show it. */
  subject?: string;
}

export interface GenerateReportResponse {
  html: string;
  templateId: string;
  reportTitle: string;
  /** Id of the auto-saved report in the user's history; null when persistence failed. */
  reportId: number | null;
}

/** A row in the "Recent" report history (no html payload — kept light for the card grid). */
export interface SavedReportSummary {
  id: number;
  title: string;
  subject: string | null;
  templateId: string | null;
  createdAt: string;
  updatedAt: string;
}

/** A full saved report, including its html, for reopening in the editor. */
export interface SavedReport extends SavedReportSummary {
  html: string;
}

export interface SaveReportRequest {
  title: string;
  subject?: string | null;
  templateId?: string | null;
  html: string;
}

export interface ReportEditRequest {
  prompt: string;
  currentHtml: string;
}

export interface ReportEditResponse {
  kind: 'HTML' | 'MESSAGE';
  html: string | null;
  message: string | null;
}

/** Where a mark sits on its slide, as fractions (0–1) of the slide width/height. */
export interface MarkBox {
  /** Zero-based slide/page index. */
  slide: number;
  x: number;
  y: number;
  w: number;
  h: number;
}

export interface TemplateMark {
  /** Hidden structural id of the node the value is written into; never shown to the user. */
  location: string;
  /** "Slide 2 · Year of investment" — groups the row under its slide + section title. */
  group: string;
  /** "Sector" — the field name shown in the outline. */
  label: string;
  /** Value kind: DATE | VALUE | CURRENCY | PROSE | LIST. */
  type: string;
  /** "the sector of Agrid" — editable free-text the fill step generates from. */
  instruction: string;
  /** On-slide location for the review-overlay pin; null when geometry is unavailable. */
  box?: MarkBox | null;
  /** Render this section as a chart instead of text: null/undefined = text, 'PIE'/'BAR' = chart. */
  chartKind?: string | null;
  /** Resolved text from the previous fill; sent back so an unchanged box isn't regenerated. Cleared on edit. */
  cachedValue?: string | null;
}

/** One chart's grounded series, returned with a filled template for live preview. */
export interface ChartSeries {
  location: string;
  kind: string;
  labels: string[];
  values: number[];
}

export interface MarkTemplateResponse {
  kind: 'MARKED' | 'MESSAGE';
  marks: TemplateMark[];
  /** One faithful base64 PNG (data URL) per slide; empty when rendering is unavailable. */
  slideImages: string[];
  message: string | null;
}

export interface FillTemplateResponse {
  kind: 'FILLED' | 'MESSAGE';
  slidesHtml: string | null;
  /** Faithful PNG (data URL) per slide of the actual filled deck; falls back to slidesHtml when empty. */
  slideImages?: string[];
  /** Resolved text per submitted mark, in order — cache these so a re-fill only regenerates edits. */
  markValues?: string[];
  fileBase64: string | null;
  contentType: string | null;
  extension: string | null;
  message: string | null;
  /** Field labels that had no data and were left blank ("—"). */
  unfilledSlots?: string[];
  /** Grounded chart series for live preview (the document already embeds the chart image). */
  charts?: ChartSeries[];
  /** Conversational reply for the chat-edit flow ("Updated the Investment thesis."); null on a plain fill. */
  reply?: string | null;
}

@Injectable({ providedIn: 'root' })
export class AiReportingService extends BaseHttpService {
  private readonly uri = `${this.baseResourceURI}/ai/reporting`;

  constructor(private readonly httpClient: HttpClient) {
    super('');
  }

  generateOutline(subject: string): Observable<BackendOutlineResponse> {
    const options = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      withCredentials: true,
    };
    return this.httpClient.post<BackendOutlineResponse>(`${this.uri}/outline`, { subject }, options);
  }

  editOutline(prompt: string, currentOutline: BackendOutlineDto): Observable<BackendOutlineResponse> {
    const options = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      withCredentials: true,
    };
    const request: OutlineEditRequest = { prompt, currentOutline };
    return this.httpClient.post<BackendOutlineResponse>(`${this.uri}/outline/edit`, request, options);
  }

  generateReport(request: GenerateReportRequest): Observable<GenerateReportResponse> {
    const options = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      withCredentials: true,
    };
    return this.httpClient.post<GenerateReportResponse>(`${this.uri}/generate`, request, options);
  }

  /** Lists the connected user's saved reports, most recently updated first (no html payload). */
  listReports(): Observable<SavedReportSummary[]> {
    return this.httpClient.get<SavedReportSummary[]>(`${this.uri}/reports`, {
      withCredentials: true,
    });
  }

  /** Loads a full saved report (including html) so it can be reopened in the editor. */
  getReport(id: number): Observable<SavedReport> {
    return this.httpClient.get<SavedReport>(`${this.uri}/reports/${id}`, {
      withCredentials: true,
    });
  }

  /** Saves a brand-new report to history and returns it with its assigned id. */
  saveReport(request: SaveReportRequest): Observable<SavedReport> {
    return this.httpClient.post<SavedReport>(`${this.uri}/reports`, request, {
      withCredentials: true,
    });
  }

  /** Overwrites an existing saved report after the user edited it. */
  updateReport(id: number, request: SaveReportRequest): Observable<SavedReport> {
    return this.httpClient.put<SavedReport>(`${this.uri}/reports/${id}`, request, {
      withCredentials: true,
    });
  }

  /** Removes a report from the user's history. */
  deleteReport(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.uri}/reports/${id}`, {
      withCredentials: true,
    });
  }

  async generateReportStream(
    request: GenerateReportRequest,
    onProgress: (current: number, total: number, title: string) => void,
    onComplete: (html: string) => void,
    onError: (message: string) => void,
    onSaved?: (reportId: number) => void
  ): Promise<void> {
    const url = `${this.uri}/generate/stream`;
    let response: Response;
    try {
      response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Accept: 'text/event-stream' },
        credentials: 'include',
        body: JSON.stringify(request),
      });
    } catch (networkError) {
      onError('Network error: could not reach the server.');
      return;
    }

    if (!response.ok) {
      onError(`Report generation failed (${response.status}).`);
      return;
    }

    if (!response.body) {
      onError('No response body received.');
      return;
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder('utf-8');
    let buffer = '';

    try {
      while (true) {
        const { value, done } = await reader.read();
        if (done) break;
        if (value) {
          buffer += decoder.decode(value, { stream: true });
          const parts = buffer.split('\n\n');
          buffer = parts.pop() ?? '';
          for (const part of parts) {
            const data = part.replace(/^data:\s*/gm, '').trim();
            if (!data) continue;
            try {
              const event = JSON.parse(data);
              if (event.type === 'progress') {
                onProgress(event.current, event.total, event.title);
              } else if (event.type === 'complete') {
                onComplete(event.html);
              } else if (event.type === 'saved') {
                if (typeof event.reportId === 'number') onSaved?.(event.reportId);
              } else if (event.type === 'error') {
                onError(event.message ?? 'Unknown error');
              }
            } catch {
              // malformed event — skip
            }
          }
        }
      }
    } catch {
      onError('An error occurred while reading the response stream.');
    } finally {
      reader.releaseLock();
    }
  }

  /** Phase 1 — upload an unmarked template; the system returns marks for the user to verify/edit. */
  markTemplate(file: File, subject: string): Observable<MarkTemplateResponse> {
    const form = new FormData();
    form.append('file', file);
    form.append('subject', subject);
    return this.httpClient.post<MarkTemplateResponse>(`${this.uri}/template/mark`, form, {
      withCredentials: true,
    });
  }

  /** Phase 2 — submit the user-verified marks; the system fills them with real data in place. */
  fillTemplate(file: File, subject: string, marks: TemplateMark[]): Observable<FillTemplateResponse> {
    const form = new FormData();
    form.append('file', file);
    form.append('subject', subject);
    form.append('marks', JSON.stringify(marks));
    return this.httpClient.post<FillTemplateResponse>(`${this.uri}/template/fill`, form, {
      withCredentials: true,
    });
  }

  /** Phase 2 (chat edit) — a natural-language change to the filled result; re-fills only edited boxes. */
  editTemplate(
    file: File,
    subject: string,
    marks: TemplateMark[],
    prompt: string
  ): Observable<FillTemplateResponse> {
    const form = new FormData();
    form.append('file', file);
    form.append('subject', subject);
    form.append('marks', JSON.stringify(marks));
    form.append('prompt', prompt);
    return this.httpClient.post<FillTemplateResponse>(`${this.uri}/template/edit`, form, {
      withCredentials: true,
    });
  }

  editReport(request: ReportEditRequest): Observable<ReportEditResponse> {
    const options = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      withCredentials: true,
    };
    return this.httpClient.post<ReportEditResponse>(`${this.uri}/report/edit`, request, options);
  }

  exportToPdf(html: string, filename: string): Observable<Blob> {
    const options = {
      responseType: 'blob' as const,
      withCredentials: true,
    };
    const request = { html, filename };
    return this.httpClient.post(`${this.uri}/export/pdf`, request, options) as Observable<Blob>;
  }

  exportToWord(html: string, filename: string): Observable<Blob> {
    const options = {
      responseType: 'blob' as const,
      withCredentials: true,
    };
    const request = { html, filename };
    return this.httpClient.post(`${this.uri}/export/word`, request, options) as Observable<Blob>;
  }

  exportToPptx(html: string, filename: string): Observable<Blob> {
    const options = {
      responseType: 'blob' as const,
      withCredentials: true,
    };
    const request = { html, filename };
    return this.httpClient.post(`${this.uri}/export/pptx`, request, options) as Observable<Blob>;
  }
}
