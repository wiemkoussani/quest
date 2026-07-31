import { Injectable } from '@angular/core';
import { Observable, of, Subject } from 'rxjs';
import { DashboardLayoutService } from './dashboard-layout.service';
import { WidgetsConfigService } from './widgets-config.service';
import { switchMap, tap } from 'rxjs/operators';
import { Filter } from '../models/Filter';
import { COUNTRIES } from '../store/countriesData';
@Injectable({
  providedIn: 'root',
})
export class MapChartServiceService {
  initialData = new Observable<any>();
  updatedFilter = new Subject<any>();
  transformedData = [];
  filterCounter = 0;
  filter: any;
  constructor(private dashboardLayoutService: DashboardLayoutService) {}

  transformCountry(country: string): string {
    return COUNTRIES.filter((e) => e.name === country)[0].code.toLowerCase();
  }
  getFilter() {
    this.updatedFilter.subscribe((res) => {
      this.filter = res;
    });
  }

  processData(filter) {
    let countriesMap: Map<string, any[]> = new Map<string, any[]>();
    let inPorfolioCompanies = [];
    let exitedCompanies = [];
    return this.dashboardLayoutService.getMapChartData(filter).pipe(
      switchMap((stats) => {
        if (stats) {
          stats.forEach((e) => {
            inPorfolioCompanies.push([this.transformCountry(e.countryName), e.numberOfInPortfolioCompanies]);
            exitedCompanies.push([this.transformCountry(e.countryName), e.numberOfExitedCompanies]);
          });
          countriesMap.set('inPortfolioCompanies', inPorfolioCompanies);
          countriesMap.set('exitedCompanies', exitedCompanies);
          return of(countriesMap);
        }
        countriesMap.set('inPortfolioCompanies', []);
        countriesMap.set('exitedCompanies', []);
        return of(countriesMap);
      }),
    );
  }
  getData() {
    this.getFilter();
    if (this.filter) {
      return this.processData(this.filter);
    }
    return this.processData(new Filter());
  }
}
