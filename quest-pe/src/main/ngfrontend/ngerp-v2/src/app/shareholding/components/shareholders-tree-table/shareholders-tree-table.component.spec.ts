import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ShareholdersTreeTableComponent } from './shareholders-tree-table.component';

describe('ShareholdersTreeTableComponent', () => {
  let component: ShareholdersTreeTableComponent;
  let fixture: ComponentFixture<ShareholdersTreeTableComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ShareholdersTreeTableComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ShareholdersTreeTableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
