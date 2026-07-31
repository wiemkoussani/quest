import { TestBed, inject } from '@angular/core/testing';

import { ShareholdingService } from './shareholding.service';

describe('ShareholdingService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ShareholdingService],
    });
  });

  it('should be created', inject([ShareholdingService], (service: ShareholdingService) => {
    expect(service).to.exist;
  }));
});
