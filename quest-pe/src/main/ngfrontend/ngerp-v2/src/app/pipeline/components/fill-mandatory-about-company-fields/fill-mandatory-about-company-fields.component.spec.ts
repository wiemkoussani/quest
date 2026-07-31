import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FillMandatoryAboutCompanyFieldsComponent } from './fill-mandatory-about-company-fields.component';

describe('FillMandatoryAboutCompanFieldsComponent', () => {
  let component: FillMandatoryAboutCompanyFieldsComponent;
  let fixture: ComponentFixture<FillMandatoryAboutCompanyFieldsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FillMandatoryAboutCompanyFieldsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FillMandatoryAboutCompanyFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
