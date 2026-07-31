import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InvestorportalmanagementComponent } from './investor-portal-management.component';

describe('InvestorportalmanagementComponent', () => {
  let component: InvestorportalmanagementComponent;
  let fixture: ComponentFixture<InvestorportalmanagementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InvestorportalmanagementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorportalmanagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
