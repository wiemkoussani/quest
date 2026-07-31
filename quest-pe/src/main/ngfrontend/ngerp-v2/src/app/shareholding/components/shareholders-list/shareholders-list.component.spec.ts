import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ShareholdersListComponent } from './shareholders-list.component';

describe('ShareholdersListComponent', () => {
  let component: ShareholdersListComponent;
  let fixture: ComponentFixture<ShareholdersListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ShareholdersListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ShareholdersListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
