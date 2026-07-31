import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { ActiveInvestorComponent } from './active-investor.component';

describe('ActiveInvestorComponent', () => {
  let component: ActiveInvestorComponent;
  let fixture: ComponentFixture<ActiveInvestorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ActiveInvestorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ActiveInvestorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
