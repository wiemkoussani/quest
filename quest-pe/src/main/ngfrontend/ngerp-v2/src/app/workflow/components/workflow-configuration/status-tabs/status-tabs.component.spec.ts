import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { StatusTabsComponent } from './status-tabs.component';

describe('StatusTabsComponent', () => {
  let component: StatusTabsComponent;
  let fixture: ComponentFixture<StatusTabsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [StatusTabsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StatusTabsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
