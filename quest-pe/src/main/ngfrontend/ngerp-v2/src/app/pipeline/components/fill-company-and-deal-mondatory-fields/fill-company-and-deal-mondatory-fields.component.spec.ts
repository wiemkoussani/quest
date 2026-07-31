import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FillCompanyAndDealMondatoryFieldsComponent } from './fill-company-and-deal-mondatory-fields.component';

describe('FillCompanyAndDealMondatoryFieldsComponent', () => {
  let component: FillCompanyAndDealMondatoryFieldsComponent;
  let fixture: ComponentFixture<FillCompanyAndDealMondatoryFieldsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FillCompanyAndDealMondatoryFieldsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FillCompanyAndDealMondatoryFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
