import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AboutDealAndCompanyFieldsComponent } from './about-deal-and-company-fields.component';

describe('AboutDealAndCompanyFieldsComponent', () => {
  let component: AboutDealAndCompanyFieldsComponent;
  let fixture: ComponentFixture<AboutDealAndCompanyFieldsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AboutDealAndCompanyFieldsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AboutDealAndCompanyFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
