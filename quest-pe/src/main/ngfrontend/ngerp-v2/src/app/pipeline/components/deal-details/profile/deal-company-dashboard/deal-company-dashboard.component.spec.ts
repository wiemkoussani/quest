import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DealCompanyDashboardComponent } from './deal-company-dashboard.component';

describe('DealCompanyDashboardComponent', () => {
  let component: DealCompanyDashboardComponent;
  let fixture: ComponentFixture<DealCompanyDashboardComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DealCompanyDashboardComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DealCompanyDashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
