import { TestBed } from '@angular/core/testing';

import { TemplateAffectationService } from './template-affectation.service';

describe('TemplateAffectationService', () => {
  let service: TemplateAffectationService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TemplateAffectationService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
