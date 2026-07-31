import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NewShareholdersComponent } from './new-shareholders.component';

describe('NewShareholdersComponent', () => {
  let component: NewShareholdersComponent;
  let fixture: ComponentFixture<NewShareholdersComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NewShareholdersComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewShareholdersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
