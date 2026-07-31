import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DataTableSettingsComponent } from './data-table-settings.component';

describe('DataTableSettingsComponent', () => {
  let component: DataTableSettingsComponent;
  let fixture: ComponentFixture<DataTableSettingsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DataTableSettingsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DataTableSettingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
