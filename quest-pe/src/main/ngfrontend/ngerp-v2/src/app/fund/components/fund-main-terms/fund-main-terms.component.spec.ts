import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FundMainTermsComponent } from './fund-main-terms.component';

describe('FundMainTermsComponent', () => {
  let component: FundMainTermsComponent;
  let fixture: ComponentFixture<FundMainTermsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FundMainTermsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FundMainTermsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
