import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { ActiveInvestorSelectionComponent } from './active-investor-selection.component';

describe('ActiveInvestorSelectionComponent', () => {
  let component: ActiveInvestorSelectionComponent;
  let fixture: ComponentFixture<ActiveInvestorSelectionComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ActiveInvestorSelectionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ActiveInvestorSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
