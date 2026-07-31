import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FundDatesComponent } from './fund-dates.component';

describe('FundDatesComponent', () => {
  let component: FundDatesComponent;
  let fixture: ComponentFixture<FundDatesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FundDatesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FundDatesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
