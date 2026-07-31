import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddCustomTabViewDialogComponent } from './add-custom-tab-view-dialog.component';

describe('AddCustomTabViewDialogComponent', () => {
  let component: AddCustomTabViewDialogComponent;
  let fixture: ComponentFixture<AddCustomTabViewDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddCustomTabViewDialogComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCustomTabViewDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
