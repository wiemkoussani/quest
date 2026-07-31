import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InvestorsLoansConfigurationComponent } from './investors-loans-configuration.component';

describe('InvestorsLoansConfigurationComponent', () => {
  let component: InvestorsLoansConfigurationComponent;
  let fixture: ComponentFixture<InvestorsLoansConfigurationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InvestorsLoansConfigurationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorsLoansConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
