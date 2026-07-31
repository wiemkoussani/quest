import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UpdateFieldSetDialogComponent } from './update-field-set-dialog.component';

describe('UpdateFieldSetDialogComponent', () => {
  let component: UpdateFieldSetDialogComponent;
  let fixture: ComponentFixture<UpdateFieldSetDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UpdateFieldSetDialogComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdateFieldSetDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
