import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InvestmentParametersComponent } from './investment-parameters.component';

describe('InvestmentParametersComponent', () => {
  let component: InvestmentParametersComponent;
  let fixture: ComponentFixture<InvestmentParametersComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InvestmentParametersComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestmentParametersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
