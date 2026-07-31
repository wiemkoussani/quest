import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GoogleContactImportComponent } from './google-contact-import.component';

describe('GoogleContactImportComponent', () => {
  let component: GoogleContactImportComponent;
  let fixture: ComponentFixture<GoogleContactImportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GoogleContactImportComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GoogleContactImportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
