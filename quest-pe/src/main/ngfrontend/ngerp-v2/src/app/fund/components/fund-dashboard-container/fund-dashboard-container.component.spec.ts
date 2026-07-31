import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FundDashboardContainerComponent } from './fund-dashboard-container.component';

describe('FundDashboardContainerComponent', () => {
  let component: FundDashboardContainerComponent;
  let fixture: ComponentFixture<FundDashboardContainerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FundDashboardContainerComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FundDashboardContainerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
