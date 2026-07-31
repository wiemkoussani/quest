/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
import { ComplianceAlertService } from './compliance-alert.service';

describe('Service: ComplianceAlert', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ComplianceAlertService],
    });
  });

  it('should ...', inject([ComplianceAlertService], (service: ComplianceAlertService) => {
    expect(service).to.exist;
  }));
});
