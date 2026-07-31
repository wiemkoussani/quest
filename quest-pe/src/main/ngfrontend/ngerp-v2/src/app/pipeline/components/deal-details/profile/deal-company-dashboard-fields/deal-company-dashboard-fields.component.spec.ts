import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealCompanyDashboardFieldsComponent } from './deal-company-dashboard-fields.component';

describe('DealCompanyDashboardFieldsComponent', () => {
  let component: DealCompanyDashboardFieldsComponent;
  let fixture: ComponentFixture<DealCompanyDashboardFieldsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealCompanyDashboardFieldsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealCompanyDashboardFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
