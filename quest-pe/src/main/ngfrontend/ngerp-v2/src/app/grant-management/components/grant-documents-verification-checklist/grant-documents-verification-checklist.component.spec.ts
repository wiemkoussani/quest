import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantDocumentsVerificationChecklistComponent } from './grant-documents-verification-checklist.component';

describe('GrantDocumentsVerificationChecklistComponent', () => {
  let component: GrantDocumentsVerificationChecklistComponent;
  let fixture: ComponentFixture<GrantDocumentsVerificationChecklistComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantDocumentsVerificationChecklistComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantDocumentsVerificationChecklistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
