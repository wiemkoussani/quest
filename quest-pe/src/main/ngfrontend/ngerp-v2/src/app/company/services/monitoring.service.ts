import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, TimeoutError, of, tap, timeout } from 'rxjs';
import { AppConstants } from 'utils-lib';
import { ArticleResultDTO } from './news-scraper.service';

export interface MonitoringAnalysisDTO {
  analysis: string;
  risk_level: string;
  confidence_explanation: string;
  strengths?: string[];
  weaknesses?: string[];
  opportunities?: string[];
  threats?: string[];
}

/** Per-article signal extracted by Stage 1 of the monitoring pipeline. */
export interface ArticleSignalDTO {
  entity: string | null;
  event_type: string | null;
  source_type: string | null;
  pe_relevance: string | null;
  deal_size_usd: number | null;
  counterparty: string | null;
  extracted_figures: string | null;
  key_signal: string | null;
}

export interface AlertDTO {
  type: 'risk' | 'opportunity';
  severity: 'high' | 'medium' | 'watch';
  category: string;
  title: string;
  body: string;
  sourceField: string;
  recommendation: string;
}

export interface MonitoringResponseDTO {
  company: string;
  generated_at: string;
  analysis: MonitoringAnalysisDTO;
  signal_count: number;
  stress_signal_count: number;
  source_articles: ArticleResultDTO[];
  article_signals: ArticleSignalDTO[];
  alerts: AlertDTO[];
  lookback_days: number;
}

export { TimeoutError };

@Injectable({ providedIn: 'root' })
export class MonitoringService {
  private readonly baseUrl = AppConstants.BASE_URL;
  private readonly cache = new Map<string, MonitoringResponseDTO>();

  constructor(private http: HttpClient) {}

  getCachedMonitoring(cacheKey: string): MonitoringResponseDTO | null {
    return this.cache.get(cacheKey) ?? null;
  }

  cacheMonitoring(cacheKey: string, response: MonitoringResponseDTO): void {
    if (!cacheKey) {
      return;
    }

    this.cache.set(cacheKey, response);
  }

  exportPdf(companyName: string, _report: MonitoringResponseDTO): Observable<Blob> {
    // Use the GET endpoint — the backend serves the cached report generated during analysis.
    // This avoids re-serializing the full report body and works reliably with any Java record/DTO.
    return this.http.get(
      `${this.baseUrl}/monitoring/${encodeURIComponent(companyName)}/export/pdf`,
      { responseType: 'blob', withCredentials: true },
    );
  }

  getMonitoring(companyName: string, cacheKey?: string, forceRefresh = false): Observable<MonitoringResponseDTO> {
    if (!forceRefresh) {
      const cached = this.getCachedMonitoring(cacheKey || companyName);
      if (cached) {
        return of(cached);
      }
    }

    return this.http.get<MonitoringResponseDTO>(
      `${this.baseUrl}/companies/${encodeURIComponent(companyName)}/intelligence-monitoring`,
      { withCredentials: true },
    ).pipe(
      // Worst case: extraction (~6 min on 160-article sweeps) + analysis (~1 min)
      // + judge incl. one retry against a 5-min NIM gateway timeout (~10 min).
      timeout(1_200_000),
      tap((response) => {
        this.cacheMonitoring(companyName, response);
        if (cacheKey && cacheKey !== companyName) {
          this.cacheMonitoring(cacheKey, response);
        }
        if (response.company) {
          this.cacheMonitoring(response.company, response);
        }
      }),
    );
  }
}
