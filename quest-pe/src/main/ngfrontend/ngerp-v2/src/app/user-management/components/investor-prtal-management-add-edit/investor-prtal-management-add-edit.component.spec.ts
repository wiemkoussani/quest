import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InvestorPrtalManagementAddEditComponent } from './investor-prtal-management-add-edit.component';

describe('InvestorPrtalManagementAddEditComponent', () => {
  let component: InvestorPrtalManagementAddEditComponent;
  let fixture: ComponentFixture<InvestorPrtalManagementAddEditComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InvestorPrtalManagementAddEditComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorPrtalManagementAddEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
