import { TestBed } from '@angular/core/testing';

import { BidirectionalRelationService } from './bidirectional-relation.service';

describe('BidirectionalRelationServiceService', () => {
  let service: BidirectionalRelationService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(BidirectionalRelationService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
