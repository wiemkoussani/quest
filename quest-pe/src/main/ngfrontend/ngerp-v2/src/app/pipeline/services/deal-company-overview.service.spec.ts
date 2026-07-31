import { TestBed, inject } from '@angular/core/testing';

import { DealCompanyOverviewService } from './deal-company-overview.service';

describe('DealCompanyOverviewService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [DealCompanyOverviewService],
    });
  });

  it('should be created', inject([DealCompanyOverviewService], (service: DealCompanyOverviewService) => {
    expect(service).to.exist;
  }));
});
