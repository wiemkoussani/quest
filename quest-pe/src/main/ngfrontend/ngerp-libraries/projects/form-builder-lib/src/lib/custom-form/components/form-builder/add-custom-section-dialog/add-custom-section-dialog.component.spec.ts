import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddCustomSectionDialogComponent } from './add-custom-section-dialog.component';

describe('AddCustomSectionDialogComponent', () => {
  let component: AddCustomSectionDialogComponent;
  let fixture: ComponentFixture<AddCustomSectionDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddCustomSectionDialogComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCustomSectionDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
