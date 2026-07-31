import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CompanyStatusComponent } from './company-status.component';

describe('CompanyStatusComponent', () => {
  let component: CompanyStatusComponent;
  let fixture: ComponentFixture<CompanyStatusComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CompanyStatusComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompanyStatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
