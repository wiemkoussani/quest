import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpecialRightsAndTermsComponent } from './special-rights-and-terms.component';

describe('SpecialRightsAndTermsComponent', () => {
  let component: SpecialRightsAndTermsComponent;
  let fixture: ComponentFixture<SpecialRightsAndTermsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SpecialRightsAndTermsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SpecialRightsAndTermsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
