import { TestBed, inject } from '@angular/core/testing';

import { ConflectedContactService } from './conflected-contact.service';

describe('ConflectedContactService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ConflectedContactService],
    });
  });

  it('should be created', inject([ConflectedContactService], (service: ConflectedContactService) => {
    expect(service).to.exist;
  }));
});
