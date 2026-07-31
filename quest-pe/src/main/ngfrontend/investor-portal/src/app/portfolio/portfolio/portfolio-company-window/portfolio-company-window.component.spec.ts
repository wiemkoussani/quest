import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PortfolioCompanyWindowComponent } from './portfolio-company-window.component';

describe('PortfolioCompanyWindowComponent', () => {
  let component: PortfolioCompanyWindowComponent;
  let fixture: ComponentFixture<PortfolioCompanyWindowComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [PortfolioCompanyWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PortfolioCompanyWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
