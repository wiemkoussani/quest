import { TestBed, inject } from '@angular/core/testing';

import { CustomChecklistService } from './custom-checklist.service';

describe('CustomChecklistService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [CustomChecklistService],
    });
  });

  it('should be created', inject([CustomChecklistService], (service: CustomChecklistService) => {
    expect(service).to.exist;
  }));
});
