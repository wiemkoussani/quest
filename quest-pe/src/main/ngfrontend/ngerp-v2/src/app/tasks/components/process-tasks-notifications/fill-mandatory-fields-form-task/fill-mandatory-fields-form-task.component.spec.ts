import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FillMandatoryFieldsFormTaskComponent } from './fill-mandatory-fields-form-task.component';

describe('FillMandatoryFieldsFormTaskComponent', () => {
  let component: FillMandatoryFieldsFormTaskComponent;
  let fixture: ComponentFixture<FillMandatoryFieldsFormTaskComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FillMandatoryFieldsFormTaskComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FillMandatoryFieldsFormTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
