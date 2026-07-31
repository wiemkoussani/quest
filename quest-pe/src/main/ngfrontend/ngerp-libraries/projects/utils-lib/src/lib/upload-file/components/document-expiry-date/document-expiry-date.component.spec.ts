import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DocumentExpiryDateComponent } from './document-expiry-date.component';

describe('DocumentExpiryDateComponent', () => {
  let component: DocumentExpiryDateComponent;
  let fixture: ComponentFixture<DocumentExpiryDateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentExpiryDateComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DocumentExpiryDateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
