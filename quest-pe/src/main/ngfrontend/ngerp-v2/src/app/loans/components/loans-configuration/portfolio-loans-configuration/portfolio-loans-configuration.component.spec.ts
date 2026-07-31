import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PortfolioLoansConfigurationComponent } from './portfolio-loans-configuration.component';

describe('PortfolioLoansConfigurationComponent', () => {
  let component: PortfolioLoansConfigurationComponent;
  let fixture: ComponentFixture<PortfolioLoansConfigurationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [PortfolioLoansConfigurationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PortfolioLoansConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
