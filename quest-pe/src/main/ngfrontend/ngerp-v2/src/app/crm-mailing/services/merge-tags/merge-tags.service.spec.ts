import { TestBed } from '@angular/core/testing';

import { MergeTagsService } from './merge-tags.service';

describe('MergeTagsService', () => {
  let service: MergeTagsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MergeTagsService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
