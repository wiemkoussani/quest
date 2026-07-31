import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { NotificationStatusEnum, AIUser, UserManagement, AfricinvestEntity, TagParameters } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { UsersService } from 'src/app/user-management/services/users.services';
import { Post } from '../../models/post';
import { PostService } from '../../services/post.service';
import Tribute from 'tributejs';
import { FormGroup } from '@angular/forms';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { AutoComplete } from 'primeng/autocomplete';
import { CustomSearchEntityEnum, SearchableEntityEnum } from 'utils-lib';
import { PostVisibility, PostVisibilityTranslationMap } from '../../models/postVisibility.enum';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-add-post',
  templateUrl: './add-post.component.html',
  styleUrls: ['./add-post.component.css'],
})
export class AddPostComponent implements OnInit {
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  @Output() onDataChange = new EventEmitter<any>();

  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;

  post: Post = new Post();
  currentUser: AIUser;
  froalaOptions: Object;
  users: UserManagement[] = [];
  userNames: any[] = [];
  tribute: Tribute<any>;
  selectedItems: any[] = [];
  documents: any[] = [];
  formGroup: FormGroup;
  tagParam: TagParameters = new TagParameters();
  addedTags: number;
  relatedTo: AfricinvestEntity;
  relatedToParam: any[] = [];
  editMode: boolean = false;
  isDealOrFundRelated = false;
  postVisibilities = Object.values(PostVisibility);
  searchableEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.FUND, CustomSearchEntityEnum.DEAL];
  postVisiblityTranslationMap = PostVisibilityTranslationMap;

  constructor(
    private postService: PostService,
    private usersService: UsersService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
  ) {}

  ngOnInit(): void {
    this.getPostFromDataInput();
    this.getUsers();
    this.getCurrentUser();
    this.initializeFroalaOptions();
    this.setDocuments();
    this.initiateRelatedTo();
    this.initiateEditMode();
  }

  getPostFromDataInput() {
    this.data.post != null ? (this.post = this.data.post) : (this.post = new Post());
  }

  getCurrentUser() {
    this.usersService.getUser().subscribe((res) => {
      this.currentUser = res;
    });
  }

  getUsers() {
    this.postService.getUsers().subscribe((res) => {
      this.users = res;
      this.userNames = this.users.map((user) => ({
        key: `${user.firstName} ${user.lastName}`,
        value: `${user.firstName} ${user.lastName}`,
        id: user.id,
      }));
    });
  }

  initializeFroalaOptions() {
    let self = this;
    this.tribute = new Tribute({
      values: this.userNames,
      selectTemplate(item) {
        self.selectedItems.push(item.original);
        return `<span class="fr-deletable fr-tribute" contenteditable="false" ">@${item.original.key}</a><a style="display: none">${item.original.id}</a></span>`;
      },
      menuItemTemplate(item) {
        return item.string;
      },
    });
    this.froalaOptions = {
      heightMin: 100,
      heightMax: 100,
      toolbarButtons: [
        'bold',
        'italic',
        'underline',
        'strikeThrough',
        '|',
        'embedly',
        'insertLink',
        'insertTable',
        'quickInsert',
        '|',
        'emoticons',
        'specialCharacters',
        'insertHR',
        'selectAll',
        'clearFormatting',
        '|',
        'spellChecker',
        'html',
        '|',
        'undo',
        'redo',
      ],
      quickInsertTags: [''],
      key: '8SXSJ1LHAFJVCXCLS==',
      placeholderText: 'New Message',
      events: {
        'froalaEditor.initialized'(e, editor) {
          self.tribute.attach(editor.el);
          document.getElementById('froala-editor').addEventListener('tribute-replaced', (e) => {});
          editor.events.on(
            'keydown',
            (e) => {
              if (e.which == 13 && self.tribute.isActive) {
                return false;
              }
            },
            true,
          );
        },
      },
    };
  }

  cancel() {
    this.closeEvent.emit();
  }

  savePost() {
    this.post.author = this.currentUser;
    this.post.document = this.documents[0];
    let dealId = this.getDealId();
    let entityId = this.getEntityId();
    this.postService.addPost(this.post, dealId, entityId).subscribe((data) => {
      this.post = data;
      this.handleSuccess('Post added successfully');
      this.dataChangeEvent.emit(this.post);
      this.closeEvent.emit();
    });
    this.onDataChange.emit(this.post);
  }

  getDealId(): number | null {
    return this.relatedTo?.type === 'DEAL' ? this.relatedTo.id : null;
  }

  getEntityId(): number | null {
    return this.relatedTo?.type && this.relatedTo.type !== 'DEAL' ? this.relatedTo.id : null;
  }

  handleSuccess(message) {
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, message);
  }

  searchTags(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.tagParam.filteredTag = [...aux];
    });
    this.tagParam.newTag = event.query;
  }

  transformTagToTagObject(event) {
    if (this.tagParam.newTag) {
      if (isNil(this.tagParam.tag)) {
        if (
          this.tagParam.newTag.startsWith('#') &&
          !this.tagParam.filteredTag.find((el) => el.name == this.tagParam.newTag) &&
          !this.post.tags.find((el) => el.name == this.tagParam.newTag)
        ) {
          let item = new AfricinvestEntity();
          item.name = this.tagParam.newTag;
          item.type = 'TAG';
          this.post.tags.push(item);
          this.tagParam.newTag = null;
          if (this.post.tags.length - this.addedTags > 1) this.post.tags.pop();
          this.addedTags = this.post.tags.length;
          this.autoComplete.multiInputEl.nativeElement.value = '';
        }
      }
    }
  }

  unSelectTag(event) {
    if (event.id == this.tagParam.tag.id) {
      let tbl: any[] = [];
      let tag = this.tagParam.tag;
      tag.type = this.tagParam.tag.type;
      tbl.push(tag);
      this.post.tags.map((entry) => {
        tbl.push(entry);
      });
      this.post.tags = [];
      this.post.tags = [...tbl];
    }
  }

  setDocuments() {
    if (this.post?.document) {
      this.documents = [this.post.document];
    }
  }

  unselectRelatedTo() {
    this.relatedTo = null;
  }

  initiateRelatedTo() {
    if (this.data.post?.dealId) {
      this.relatedTo = new AfricinvestEntity();
      this.relatedTo.id = this.data.post.dealId;
      this.relatedTo.name = this.data.post.dealName;
      this.relatedTo.type = 'DEAL';
      this.isDealOrFundRelated = true;
    } else if (this.data.post?.fund) {
      this.relatedTo = new AfricinvestEntity();
      this.relatedTo.id = this.data.post.fund.id;
      this.relatedTo.name = this.data.post.fund.name;
      this.relatedTo.type = 'FUND';
      this.isDealOrFundRelated = true;
    } else if (this.data.dealRelated) {
      this.relatedTo = new AfricinvestEntity();
      this.relatedTo.id = this.data.deal.id;
      this.relatedTo.name = this.getDealName();
      this.relatedTo.type = 'DEAL';
      this.isDealOrFundRelated = true;
    } else if (this.data.entityRelated) {
      this.relatedTo = new AfricinvestEntity();
      this.relatedTo.id = this.data.entity.id;
      this.relatedTo.name = this.data.entity.name;
      this.relatedTo.type = 'ENTITY';
      this.isDealOrFundRelated = true;
    }
  }

  getDealName(): string {
    const { deal } = this.data;
    const dealName = deal.company.shortName;
    const fundName = deal?.fund?.name ?? 'UNSPECIFIED_FUND';

    return `${dealName}_${fundName}`;
  }

  initiateEditMode() {
    this.editMode = !!this.data.editMode;
  }
  uploadFinishedEvent($event) {
    this.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
