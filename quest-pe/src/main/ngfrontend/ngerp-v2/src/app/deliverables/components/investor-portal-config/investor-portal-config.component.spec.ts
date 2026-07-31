import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InvestorPortalConfigComponent } from './investor-portal-config.component';

describe('InvestorPortalConfigComponent', () => {
  let component: InvestorPortalConfigComponent;
  let fixture: ComponentFixture<InvestorPortalConfigComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InvestorPortalConfigComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorPortalConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
