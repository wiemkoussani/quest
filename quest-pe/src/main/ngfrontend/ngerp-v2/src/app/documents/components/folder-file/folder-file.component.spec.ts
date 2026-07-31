import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FolderFileComponent } from './folder-file.component';

describe('FolderFileComponent', () => {
  let component: FolderFileComponent;
  let fixture: ComponentFixture<FolderFileComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FolderFileComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FolderFileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
