import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ExitTermsComponent } from './exit-terms.component';

describe('ExitTermsComponent', () => {
  let component: ExitTermsComponent;
  let fixture: ComponentFixture<ExitTermsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ExitTermsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ExitTermsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
