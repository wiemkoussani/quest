import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { LoanPortionSelectComponent } from './loan-portion-select.component';

describe('LoanPortionSelectComponent', () => {
  let component: LoanPortionSelectComponent;
  let fixture: ComponentFixture<LoanPortionSelectComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LoanPortionSelectComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LoanPortionSelectComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
