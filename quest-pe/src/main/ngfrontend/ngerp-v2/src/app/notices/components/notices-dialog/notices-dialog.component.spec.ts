import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticesDialogComponent } from './notices-dialog.component';

describe('NoticesDialogComponent', () => {
  let component: NoticesDialogComponent;
  let fixture: ComponentFixture<NoticesDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticesDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticesDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
