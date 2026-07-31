import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ManageDataTableRowsComponent } from './manage-data-table-rows.component';

describe('ManageDataTableRowsComponent', () => {
  let component: ManageDataTableRowsComponent;
  let fixture: ComponentFixture<ManageDataTableRowsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ManageDataTableRowsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageDataTableRowsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
