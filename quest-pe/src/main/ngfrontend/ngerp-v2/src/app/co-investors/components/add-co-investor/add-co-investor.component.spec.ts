import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddCoInvestorComponent } from './add-co-investor.component';

describe('AddCoInvestorComponent', () => {
  let component: AddCoInvestorComponent;
  let fixture: ComponentFixture<AddCoInvestorComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddCoInvestorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCoInvestorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
