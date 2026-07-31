import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DropdownFieldSettingsComponent } from './dropdown-field-settings.component';

describe('DropdownFieldSettingsComponent', () => {
  let component: DropdownFieldSettingsComponent;
  let fixture: ComponentFixture<DropdownFieldSettingsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DropdownFieldSettingsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DropdownFieldSettingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
