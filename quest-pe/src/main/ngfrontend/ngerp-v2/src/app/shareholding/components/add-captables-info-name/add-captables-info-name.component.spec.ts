import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddCaptablesInfoNameComponent } from './add-captables-info-name.component';

describe('AddCaptablesInfoNameComponent', () => {
  let component: AddCaptablesInfoNameComponent;
  let fixture: ComponentFixture<AddCaptablesInfoNameComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddCaptablesInfoNameComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCaptablesInfoNameComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
