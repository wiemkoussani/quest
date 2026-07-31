import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CompanyPortalManagementAddEditComponent } from './company-portal-management-add-edit.component';

describe('CompanyPortalManagementAddEditComponent', () => {
  let component: CompanyPortalManagementAddEditComponent;
  let fixture: ComponentFixture<CompanyPortalManagementAddEditComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyPortalManagementAddEditComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyPortalManagementAddEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
