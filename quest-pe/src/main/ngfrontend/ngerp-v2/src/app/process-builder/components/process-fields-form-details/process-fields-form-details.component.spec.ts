import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProcessFieldsFormDetailsComponent } from './process-fields-form-details.component';

describe('ProcessFieldsFormDetailsComponent', () => {
  let component: ProcessFieldsFormDetailsComponent;
  let fixture: ComponentFixture<ProcessFieldsFormDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProcessFieldsFormDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessFieldsFormDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
