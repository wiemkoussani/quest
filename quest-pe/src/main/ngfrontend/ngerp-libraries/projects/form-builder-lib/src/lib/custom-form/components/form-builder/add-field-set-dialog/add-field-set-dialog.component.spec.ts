import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddFieldSetDialogComponent } from './add-field-set-dialog.component';

describe('AddFieldSetDialogComponent', () => {
  let component: AddFieldSetDialogComponent;
  let fixture: ComponentFixture<AddFieldSetDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddFieldSetDialogComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddFieldSetDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
