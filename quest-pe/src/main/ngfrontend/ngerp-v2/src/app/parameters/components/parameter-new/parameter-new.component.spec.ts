import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ParameterNewComponent } from './parameter-new.component';

describe('ParameterNewComponent', () => {
  let component: ParameterNewComponent;
  let fixture: ComponentFixture<ParameterNewComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ParameterNewComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ParameterNewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
