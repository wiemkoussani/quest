import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddCustomIconDialogComponent } from './add-custom-icon-dialog.component';

describe('AddCustomIconDialogComponent', () => {
  let component: AddCustomIconDialogComponent;
  let fixture: ComponentFixture<AddCustomIconDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AddCustomIconDialogComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCustomIconDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
