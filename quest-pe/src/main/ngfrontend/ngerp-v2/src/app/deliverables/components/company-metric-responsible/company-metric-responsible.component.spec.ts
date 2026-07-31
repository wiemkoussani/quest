import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { CompanyMetricResponsibleComponent } from './company-metric-responsible.component';

describe('CompanyMetricResponsibleComponent', () => {
  let component: CompanyMetricResponsibleComponent;
  let fixture: ComponentFixture<CompanyMetricResponsibleComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyMetricResponsibleComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyMetricResponsibleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
