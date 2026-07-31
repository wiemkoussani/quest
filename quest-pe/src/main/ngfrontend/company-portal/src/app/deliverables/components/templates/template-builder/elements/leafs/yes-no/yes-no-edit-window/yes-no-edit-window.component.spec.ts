import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { YesNoEditWindowComponent } from './yes-no-edit-window.component';

describe('YesNoEditWindowComponent', () => {
  let component: YesNoEditWindowComponent;
  let fixture: ComponentFixture<YesNoEditWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [YesNoEditWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(YesNoEditWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
