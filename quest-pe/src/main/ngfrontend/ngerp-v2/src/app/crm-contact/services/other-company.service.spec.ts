import { TestBed, inject } from '@angular/core/testing';

import { OtherCompanyService } from './other-company.service';

describe('OtherCompanyService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [OtherCompanyService],
    });
  });

  it('should be created', inject([OtherCompanyService], (service: OtherCompanyService) => {
    expect(service).to.exist;
  }));
});
