import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InstrumentTermsComponent } from './instrument-terms.component';

describe('InstrumentTermsComponent', () => {
  let component: InstrumentTermsComponent;
  let fixture: ComponentFixture<InstrumentTermsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InstrumentTermsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InstrumentTermsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
