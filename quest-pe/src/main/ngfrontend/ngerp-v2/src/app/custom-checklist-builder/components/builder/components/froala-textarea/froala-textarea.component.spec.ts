import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FroalaTextareaComponent } from './froala-textarea.component';

describe('FroalaTextareaComponent', () => {
  let component: FroalaTextareaComponent;
  let fixture: ComponentFixture<FroalaTextareaComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FroalaTextareaComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FroalaTextareaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
