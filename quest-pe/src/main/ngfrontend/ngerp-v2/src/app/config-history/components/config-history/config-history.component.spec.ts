import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ConfigHistoryComponent } from './config-history.component';

describe('ConfigHistoryComponent', () => {
  let component: ConfigHistoryComponent;
  let fixture: ComponentFixture<ConfigHistoryComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ConfigHistoryComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ConfigHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
