import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { TextEditWindowComponent } from './text-edit-window.component';

describe('TextEditWindowComponent', () => {
  let component: TextEditWindowComponent;
  let fixture: ComponentFixture<TextEditWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [TextEditWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TextEditWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
