import { WindowConfig, WindowUtil } from 'window-lib';
declare var $: any;
export const FULL_SCREEN: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  fullScreen: true,
};

export const PROFILE_CONFIG: WindowConfig = {
  width: 550,
  title: 'PROFILE',
};
export const ROLE_LIST_CONFIG: WindowConfig = {
  width: 700,
  title: 'Roles',
};
export const USER_ROLE_CONFIG: WindowConfig = {
  width: 600,
  title: 'USER ROLE',
};
export const EXIT_STARTED_CONFIG: WindowConfig = {
  width: 500,
};
export const CONFIGURATIONS_LISt_CONFIG: WindowConfig = {
  width: 600,
};
export const COMPARATOR_CONFIG: WindowConfig = {
  width: 800,
};
export const GLOBAL_DOCUMENTS_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
};
export const IMPACT_DATA_CONFIG: WindowConfig = {
  width: 600,
};
export const OTHER_COMPANY_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(50, 900, 1600),
  title: '',
};
export const DEFAULT_DEAL_TEAM_CONFIG: WindowConfig = {
  width: 550,
  title: 'Default Deal Team',
};
export const SMALL_WIDTH_WINDOW: WindowConfig = {
  width: 650,
};
export const MEDIUM_WIDTH_WINDOW: WindowConfig = {
  width: 1600,
};
export const PROPERTIES_WINDOWS: WindowConfig = {
  width: 400,
};
export const COMPANY_PROFILE_CONFIG: WindowConfig = {
  width: 700,
  title: 'ADD_COMPANY_PROFILE',
};

export const CONVERSATION: WindowConfig = {
  width: WindowUtil.percentageToWidth(20),
};
export const LARGE: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
};

export const MEDIUM: WindowConfig = {
  width: WindowUtil.percentageToWidth(46),
};

export const SMALL: WindowConfig = {
  width: WindowUtil.percentageToWidth(34),
};

export const X_SMALL: WindowConfig = {
  width: WindowUtil.percentageToWidth(20),
};

export const DEAL: WindowConfig = {
  width: WindowUtil.percentageToWidth(90),
};

export const PARENT_COMPONENTS: string[] = [
  'investor',
  'fund',
  'dealOverview',
  'spv',
  'company',
  'committee',
  'contact',
  'vehicle',
];

export function autoDisplayMenuItems(): void {
  $('p-menubar .main-menu .ui-menuitem')
    .mouseover(function () {
      $(this).addClass('ui-menuitem-active');
    })
    .mouseout(() => {
      $('p-menubar .main-menu .ui-menuitem').removeClass('ui-menuitem-active');
    });

  $('p-menubar .usermanagment-menu .ui-menuitem')
    .mouseover(function () {
      $(this).addClass('ui-menuitem-active');
    })
    .mouseout(() => {
      $('p-menubar .usermanagment-menu .ui-menuitem').removeClass('ui-menuitem-active');
    });
}
export function handleSidebarItemsFocus(): void {
  $('.p-menubar.investor-menu .p-menubar-root-list>.p-menuitem .p-menuitem-link').focus(function () {
    console.log('inside4');
    $('.p-menubar.investor-menu .p-menubar-root-list>.p-menuitem .p-menuitem-link.selectedMenu').removeClass(
      'selectedMenu',
    );
    $(this).addClass('selectedMenu');
  });
}
