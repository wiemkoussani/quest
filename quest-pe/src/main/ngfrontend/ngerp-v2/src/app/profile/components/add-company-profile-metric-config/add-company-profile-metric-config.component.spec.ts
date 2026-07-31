import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddCompanyProfileMetricConfigComponent } from './add-company-profile-metric-config.component';

describe('AddCompanyProfileMetricConfigComponent', () => {
  let component: AddCompanyProfileMetricConfigComponent;
  let fixture: ComponentFixture<AddCompanyProfileMetricConfigComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddCompanyProfileMetricConfigComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCompanyProfileMetricConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
