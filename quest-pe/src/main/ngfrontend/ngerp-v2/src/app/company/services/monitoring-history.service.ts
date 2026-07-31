import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppConstants } from 'utils-lib';
import { MonitoringResponseDTO } from './monitoring.service';

export interface MonitoringReportHistorySummaryDTO {
  id: number;
  company_name: string;
  generated_at: string;
  risk_level: string;
  signal_count: number;
  stress_signal_count: number;
  risk_alert_count: number;
  opp_alert_count: number;
  partial: boolean;
}

@Injectable({ providedIn: 'root' })
export class MonitoringHistoryService {
  private readonly baseUrl = AppConstants.BASE_URL;

  constructor(private http: HttpClient) {}

  getHistory(companyName: string): Observable<MonitoringReportHistorySummaryDTO[]> {
    return this.http.get<MonitoringReportHistorySummaryDTO[]>(
      `${this.baseUrl}/monitoring/${encodeURIComponent(companyName)}/history`,
      { withCredentials: true },
    );
  }

  getHistoryDetail(id: number): Observable<MonitoringResponseDTO> {
    return this.http.get<MonitoringResponseDTO>(
      `${this.baseUrl}/monitoring/history/${id}`,
      { withCredentials: true },
    );
  }

  exportHistoryPdf(id: number): Observable<Blob> {
    return this.http.get(
      `${this.baseUrl}/monitoring/history/${id}/pdf`,
      { responseType: 'blob', withCredentials: true },
    );
  }
}
