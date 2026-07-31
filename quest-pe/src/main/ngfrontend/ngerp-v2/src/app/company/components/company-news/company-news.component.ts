import { Component, Input, OnInit } from '@angular/core';
import { ArticleResultDTO, NewsScraperService } from '../../services/news-scraper.service';

export interface NewsGroup {
  label: string;
  articles: ArticleResultDTO[];
}

@Component({
  selector: 'app-company-news',
  templateUrl: './company-news.component.html',
  styleUrls: ['./company-news.component.css'],
})
export class CompanyNewsComponent implements OnInit {
  /** Company name passed from the profile — used directly without user input. */
  @Input() companyName: string = '';

  private readonly maxLookbackDays = 365;
  selectedFromDate = '';
  maxSelectableDate = '';
  minSelectableDate = '';

  groups: NewsGroup[] = [];
  isLoading = false;
  hasSearched = false;
  errorMessage: string | null = null;

  constructor(private newsScraperService: NewsScraperService) {}

  ngOnInit(): void {
    console.log(`[CompanyNews] ngOnInit companyName="${this.companyName}"`);
    this.initializeDateRange();
    if (this.companyName?.trim()) {
      this.fetchNews();
    }
  }

  onFromDateChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFromDate = input.value;
    console.log(`[CompanyNews] onFromDateChange date="${this.selectedFromDate}" daysBack=${this.getDaysBack()}`);

    if (this.companyName?.trim()) {
      this.fetchNews();
    }
  }

  fetchNews(forceRefresh = false): void {
    const query = this.companyName.trim();
    if (!query) return;

    console.log(
      `[CompanyNews] fetchNews company="${query}" forceRefresh=${forceRefresh} daysBack=${this.getDaysBack()} isLoading=${this.isLoading}`,
    );
    this.isLoading = true;
    this.hasSearched = true;
    this.errorMessage = null;
    this.groups = [];

    this.newsScraperService.getCompanyNews(query, this.getDaysBack(), forceRefresh).subscribe({
      next: (data) => {
        console.log(`[CompanyNews] got ${data.length} articles for "${query}"`);
        this.groups = this.groupByDate(data);
        this.isLoading = false;
      },
      error: (err) => {
        console.error(`[CompanyNews] fetch error for "${query}"`, err);
        this.errorMessage = 'Could not fetch news. Please try again.';
        this.isLoading = false;
      },
    });
  }

  get totalArticles(): number {
    return this.groups.reduce((sum, g) => sum + g.articles.length, 0);
  }

  private groupByDate(articles: ArticleResultDTO[]): NewsGroup[] {
    const map = new Map<string, ArticleResultDTO[]>();
    for (const article of articles) {
      const label = article.publishedAt
        ? new Date(article.publishedAt).toLocaleDateString('en-US', {
            weekday: 'long',
            year: 'numeric',
            month: 'long',
            day: 'numeric',
          })
        : 'Unknown date';
      if (!map.has(label)) map.set(label, []);
      map.get(label)!.push(article);
    }
    // Sort groups newest-first
    return [...map.entries()]
      .sort((a, b) => {
        const da = new Date(a[1][0].publishedAt ?? 0).getTime();
        const db = new Date(b[1][0].publishedAt ?? 0).getTime();
        return db - da;
      })
      .map(([label, arts]) => ({ label, articles: arts }));
  }

  getSignalClass(themes: string[] | null): string {
    const theme = themes?.[0] ?? 'OTHER';
    const map: Record<string, string> = {
      EARNINGS: 'signal-earnings',
      STRATEGY: 'signal-strategy',
      REGULATORY: 'signal-regulatory',
      MARKET_DATA: 'signal-market',
      RESEARCH: 'signal-research',
      OPINION: 'signal-opinion',
      HR_INTERNAL: 'signal-hr',
    };
    return map[theme] ?? 'signal-other';
  }

  getSignalLabel(themes: string[] | null): string {
    return themes?.[0]?.replace('_', ' ') ?? 'OTHER';
  }

  getRelevancePercent(score: number | null): number {
    if (score == null) return 0;
    return Math.round(score * 100);
  }

  trackByLabel(_: number, g: NewsGroup): string {
    return g.label;
  }

  trackById(_: number, a: ArticleResultDTO): any {
    return a.id ?? a.url;
  }

  private initializeDateRange(): void {
    this.maxSelectableDate = this.toDateInputValue(new Date());
    this.minSelectableDate = this.toDateInputValue(this.shiftDays(new Date(), -this.maxLookbackDays));
    if (!this.selectedFromDate) {
      this.selectedFromDate = this.minSelectableDate;
    }
  }

  private getDaysBack(): number {
    if (!this.selectedFromDate) return this.maxLookbackDays;

    const selected = new Date(`${this.selectedFromDate}T00:00:00`);
    if (Number.isNaN(selected.getTime())) return this.maxLookbackDays;

    const diffMs = Date.now() - selected.getTime();
    return Math.min(this.maxLookbackDays, Math.max(0, Math.floor(diffMs / (1000 * 60 * 60 * 24))));
  }

  private shiftDays(date: Date, deltaDays: number): Date {
    const shifted = new Date(date);
    shifted.setDate(shifted.getDate() + deltaDays);
    return shifted;
  }

  private toDateInputValue(date: Date): string {
    const local = new Date(date);
    local.setMinutes(local.getMinutes() - local.getTimezoneOffset());
    return local.toISOString().slice(0, 10);
  }
}

