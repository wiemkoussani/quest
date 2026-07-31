import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WaitingStateComponent } from './waiting-state.component';

describe('DownloadingFileComponent', () => {
  let component: WaitingStateComponent;
  let fixture: ComponentFixture<WaitingStateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [WaitingStateComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(WaitingStateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
