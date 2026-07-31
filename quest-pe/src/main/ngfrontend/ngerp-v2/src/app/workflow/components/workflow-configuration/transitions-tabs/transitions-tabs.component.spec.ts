import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { TransitionsTabsComponent } from './transitions-tabs.component';

describe('TransitionsTabsComponent', () => {
  let component: TransitionsTabsComponent;
  let fixture: ComponentFixture<TransitionsTabsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [TransitionsTabsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TransitionsTabsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
