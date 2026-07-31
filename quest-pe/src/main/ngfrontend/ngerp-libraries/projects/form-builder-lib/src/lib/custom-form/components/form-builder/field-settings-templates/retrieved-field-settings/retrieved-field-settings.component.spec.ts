import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RetrievedFieldSettingsComponent } from './retrieved-field-settings.component';

describe('RetrievedFieldSettingsComponent', () => {
  let component: RetrievedFieldSettingsComponent;
  let fixture: ComponentFixture<RetrievedFieldSettingsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ RetrievedFieldSettingsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RetrievedFieldSettingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
