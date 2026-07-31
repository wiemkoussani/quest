import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealCompanyDashboardContainerComponent } from './deal-company-dashboard-container.component';

describe('DealCompanyDashboardContainerComponent', () => {
  let component: DealCompanyDashboardContainerComponent;
  let fixture: ComponentFixture<DealCompanyDashboardContainerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealCompanyDashboardContainerComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealCompanyDashboardContainerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
