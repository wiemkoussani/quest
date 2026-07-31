import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { LaunchedProcessComponent } from './launched-process.component';

describe('LanchedProcessComponent', () => {
  let component: LaunchedProcessComponent;
  let fixture: ComponentFixture<LaunchedProcessComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LaunchedProcessComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LaunchedProcessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
