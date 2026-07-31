import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OutlookContactImportComponent } from './outlook-contact-import.component';

describe('OutlookContactImportComponent', () => {
  let component: OutlookContactImportComponent;
  let fixture: ComponentFixture<OutlookContactImportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OutlookContactImportComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OutlookContactImportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
