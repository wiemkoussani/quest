import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TranslateUtilService } from '../../services/translate/translate-util.service';

@Component({
  selector: 'app-filterable-column',
  templateUrl: './filterable-column.component.html',
  styleUrls: ['./filterable-column.component.css'],
})
export class FilterableColumnComponent implements OnInit {
  @Input() name: string = '';
  @Input() isIconAppear = true;
  @Output() iconClick = new EventEmitter();
  private readonly keyBeforeEntityName = 'TABLE.FILTERABLE_COLUMNS.BEFORE_ENTITY';
  private readonly keyAfterEntityName = 'TABLE.FILTERABLE_COLUMNS.AFTER_ENTITY';
  public translatedKeyBeforeEntityName = '';
  public translatedKeyAfterEntityName = '';
  public isMoseEnter: boolean;
  constructor(private translateUtilService: TranslateUtilService) {}

  ngOnInit(): void {
    this.translateUtilService.safeTranslate(this.keyBeforeEntityName).subscribe((translatedEntityName) => {
      this.translatedKeyBeforeEntityName = translatedEntityName;
    });

    this.translateUtilService.safeTranslate(this.keyAfterEntityName).subscribe((translatedEntityName) => {
      this.translatedKeyAfterEntityName = translatedEntityName;
    });
    this.translateUtilService.safeTranslate(this.name).subscribe((translatedEntityName) => {
      this.name = translatedEntityName;
    });
  }
}
