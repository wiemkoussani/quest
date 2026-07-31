import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, finalize, of, shareReplay, tap } from 'rxjs';
import { AppConstants } from 'utils-lib';

export interface ArticleResultDTO {
  id: number | null;
  title: string;
  url: string;
  source: string;
  publishedAt: string | null;
  relevanceScore: number | null;
  summary: string | null;
  rawContent: string | null;
  themes: string[] | null;
  keyEntities: string[] | null;
  companyTags: string[] | null;
}

@Injectable({ providedIn: 'root' })
export class NewsScraperService {
  private readonly baseUrl = AppConstants.BASE_URL;

  /** In-flight requests keyed by company+daysBack, so re-entering the view joins the background job instead of restarting it. */
  private readonly pending = new Map<string, Observable<ArticleResultDTO[]>>();

  /** Completed results keyed by company+daysBack, with a TTL, so a finished fetch is not restarted on reopen. */
  private readonly cache = new Map<string, { articles: ArticleResultDTO[]; at: number }>();
  private readonly cacheTtlMs = 10 * 60 * 1000;

  constructor(private http: HttpClient) {}

  getCompanyNews(companyName: string, daysBack = 730, refresh = false): Observable<ArticleResultDTO[]> {
    const key = `${companyName}|${daysBack}`;
    console.log(
      `[NewsScraperService] getCompanyNews key="${key}" refresh=${refresh} pending=${this.pending.has(key)} cached=${this.cache.has(key)}`,
    );

    if (refresh) {
      this.pending.delete(key);
      this.cache.delete(key);
      console.log(`[NewsScraperService] refresh — cleared pending+cache for "${key}"`);
    } else {
      const cached = this.cache.get(key);
      if (cached && Date.now() - cached.at < this.cacheTtlMs) {
        console.log(
          `[NewsScraperService] CACHE HIT for "${key}" (age ${Math.round((Date.now() - cached.at) / 1000)}s) — returning ${cached.articles.length} cached articles`,
        );
        return of(cached.articles);
      }

      const inFlight = this.pending.get(key);
      if (inFlight) {
        console.log(`[NewsScraperService] IN-FLIGHT reuse for "${key}" — joining existing background request`);
        return inFlight;
      }
    }

    console.log(`[NewsScraperService] STARTING new request for "${key}"`);
    const request = this.http
      .get<ArticleResultDTO[]>(`${this.baseUrl}/news/company`, {
        params: new HttpParams()
          .set('name', companyName)
          .set('daysBack', daysBack.toString())
          .set('refresh', refresh.toString()),
        withCredentials: true,
      })
      .pipe(
        tap((articles) => {
          this.cache.set(key, { articles, at: Date.now() });
          console.log(`[NewsScraperService] request COMPLETED for "${key}" — ${articles.length} articles cached`);
        }),
        finalize(() => {
          console.log(`[NewsScraperService] request terminal for "${key}"`);
          if (this.pending.get(key) === request) {
            this.pending.delete(key);
            console.log(`[NewsScraperService] pending removed for "${key}"`);
          }
        }),
        // refCount:false keeps the request alive in the background after the component
        // is destroyed, and replays the result to any late subscriber.
        shareReplay({ bufferSize: 1, refCount: false }),
      );

    this.pending.set(key, request);
    return request;
  }
}
