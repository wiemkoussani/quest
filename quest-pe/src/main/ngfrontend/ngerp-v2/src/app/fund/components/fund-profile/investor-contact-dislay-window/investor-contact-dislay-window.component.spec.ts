import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InvestorContactDislayWindowComponent } from './investor-contact-dislay-window.component';

describe('InvestorContactDislayWindowComponent', () => {
  let component: InvestorContactDislayWindowComponent;
  let fixture: ComponentFixture<InvestorContactDislayWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InvestorContactDislayWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorContactDislayWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
