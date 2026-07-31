import { TestBed, inject } from '@angular/core/testing';

import { AffinityService } from './affinity.service';

describe('AffinityService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [AffinityService],
    });
  });

  it('should be created', inject([AffinityService], (service: AffinityService) => {
    expect(service).to.exist;
  }));
});
