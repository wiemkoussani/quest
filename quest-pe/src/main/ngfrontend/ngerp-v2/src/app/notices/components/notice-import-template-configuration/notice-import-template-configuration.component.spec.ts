import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticeImportTemplateConfigurationComponent } from './notice-import-template-configuration.component';

describe('NoticeImportTemplateConfigurationComponent', () => {
  let component: NoticeImportTemplateConfigurationComponent;
  let fixture: ComponentFixture<NoticeImportTemplateConfigurationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticeImportTemplateConfigurationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticeImportTemplateConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
