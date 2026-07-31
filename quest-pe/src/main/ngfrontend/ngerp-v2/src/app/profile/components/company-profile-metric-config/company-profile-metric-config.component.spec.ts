import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CompanyProfileMetricConfigComponent } from './company-profile-metric-config.component';

describe('CompanyProfileMetricConfigComponent', () => {
  let component: CompanyProfileMetricConfigComponent;
  let fixture: ComponentFixture<CompanyProfileMetricConfigComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyProfileMetricConfigComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyProfileMetricConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
