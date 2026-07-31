import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConversionTermsComponent } from './conversion-terms.component';

describe('ConversionTermsComponent', () => {
  let component: ConversionTermsComponent;
  let fixture: ComponentFixture<ConversionTermsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ConversionTermsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ConversionTermsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
