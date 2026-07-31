import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CompanyDealComponent } from './company-deal.component';

describe('CompanyDealComponent', () => {
  let component: CompanyDealComponent;
  let fixture: ComponentFixture<CompanyDealComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyDealComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyDealComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
