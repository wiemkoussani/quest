import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CompanyportalmanagementComponent } from './company-portal-management.component';

describe('CompanyportalmanagementComponent', () => {
  let component: CompanyportalmanagementComponent;
  let fixture: ComponentFixture<CompanyportalmanagementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyportalmanagementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyportalmanagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
