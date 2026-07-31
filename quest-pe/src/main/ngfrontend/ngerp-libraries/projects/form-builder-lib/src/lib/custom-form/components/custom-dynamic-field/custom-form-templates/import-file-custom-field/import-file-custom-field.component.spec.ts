import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ImportFileCustomFieldComponent } from './import-file-custom-field.component';

describe('ImportFileCustomFieldComponent', () => {
  let component: ImportFileCustomFieldComponent;
  let fixture: ComponentFixture<ImportFileCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ImportFileCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ImportFileCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
