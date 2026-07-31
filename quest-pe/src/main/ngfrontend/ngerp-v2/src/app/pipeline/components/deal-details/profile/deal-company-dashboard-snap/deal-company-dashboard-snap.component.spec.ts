import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealCompanyDashboardSnapComponent } from './deal-company-dashboard-snap.component';

describe('DealCompanyDashboardSnapComponent', () => {
  let component: DealCompanyDashboardSnapComponent;
  let fixture: ComponentFixture<DealCompanyDashboardSnapComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealCompanyDashboardSnapComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealCompanyDashboardSnapComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
