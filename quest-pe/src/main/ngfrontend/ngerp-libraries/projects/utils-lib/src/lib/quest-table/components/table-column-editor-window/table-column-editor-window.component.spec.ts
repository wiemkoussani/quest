import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TableColumnEditorWindowComponent } from './table-column-editor-window.component';

describe('TableColumnEditorWindowComponent', () => {
  let component: TableColumnEditorWindowComponent;
  let fixture: ComponentFixture<TableColumnEditorWindowComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TableColumnEditorWindowComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TableColumnEditorWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
