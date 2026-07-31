import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FieldsetTemplateElementComponent } from './fieldset-template-element.component';

describe('FieldsetTemplateElementComponent', () => {
  let component: FieldsetTemplateElementComponent;
  let fixture: ComponentFixture<FieldsetTemplateElementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FieldsetTemplateElementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FieldsetTemplateElementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
