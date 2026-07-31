import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CompanyMetricsComponent } from './company-metrics.component';

describe('CompanyMetricsComponent', () => {
  let component: CompanyMetricsComponent;
  let fixture: ComponentFixture<CompanyMetricsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyMetricsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyMetricsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
