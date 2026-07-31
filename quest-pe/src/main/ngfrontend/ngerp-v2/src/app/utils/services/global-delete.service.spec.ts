import { TestBed, inject } from '@angular/core/testing';

import { GlobalDeleteService } from './global-delete.service';

describe('GlobalDeleteService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [GlobalDeleteService],
    });
  });

  it('should be created', inject([GlobalDeleteService], (service: GlobalDeleteService) => {
    expect(service).to.exist;
  }));
});
