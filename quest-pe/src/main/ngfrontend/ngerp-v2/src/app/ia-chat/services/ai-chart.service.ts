import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import Highcharts from 'highcharts';
import { ChartGenerationResponse } from '../models/ChartGenerationResponse';
import { CustomerResponse } from '../../utils/models/CustomerResponse';

@Injectable({
  providedIn: 'root',
})
export class AiChartService extends BaseHttpService {
  uri = `${this.baseResourceURI}/charts`;

  constructor(private httpClient: HttpClient) {
    super('');
  }

  /**
   * Retrieves a chart configuration based on a company ID, category name, and user query.
   *
   * This method sends a GET request to the backend to fetch an AI-generated
   * or pre-defined chart for the specified company and category.
   * It is typically used when the user requests a new chart (not a customization of an existing one).
   *
   * @param companyId The unique identifier of the company.
   * @param categoryName The category name used to classify the chart (e.g., "Revenue", "Expenses").
   * @param userQuery A natural language query describing the desired chart or data focus.
   * @returns An `Observable<any>` that emits the chart configuration (`Highcharts.Options`).
   */
  getChartFromCompanyMetrics(userQuery: string): Observable<CustomerResponse<ChartGenerationResponse>> {
    const params = new HttpParams().set('userQuery', userQuery);
    return this.httpClient.get<CustomerResponse<ChartGenerationResponse>>(this.uri, { params, withCredentials: true });
  }

  /**
   * Customizes an existing chart configuration using AI.
   *
   * Sends a PUT request to the backend with the current chart configuration
   * and the user’s natural language query describing the desired modifications.
   *
   * @param chartOptions The current Highcharts configuration to modify.
   * @param userQuery The user’s text query describing how to change the chart.
   * @returns An `Observable<Highcharts.Options>` that emits the updated chart configuration.
   */
  customizeChart(chartOptions: Highcharts.Options, userQuery: string) {
    const url = `${this.uri}/custom`;
    const params = new HttpParams().set('user_query', userQuery);
    const body = chartOptions;
    return this.httpClient.put(url, body, { params, withCredentials: true });
  }
}
