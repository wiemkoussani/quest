export const INTRO_CONFIG_COMMITEE = {
  committeeList: {
    steps: [
      {
        title: 'Welcome to the Committee Module',
        intro:
          'This module allows you to <strong>create, manage and track</strong> all committees involved in the investment process.<br><br>You can easily access the list of committees, apply filters, create new committees and manage their actions.',
        position: 'bottom',
      },
      {
        element: '#addCommitteeButton',
        title: 'Create a Committee',
        intro: 'Click this button to <strong>create a new committee</strong>.',
        position: 'left',
      },
      {
        element: '#committeeListSpeedDial',
        title: 'Quick Actions',
        intro:
          'Click this button to open the <strong>quick actions menu</strong>.<br><br>' +
          'It provides additional tools to manage the committee list, such as <strong>exporting data</strong> and <strong>customizing the column view</strong>.',
        position: 'left',
      },
      {
        element: '#committeeFilterButton',
        title: 'Filter Committees',
        intro:
          'Use this filter to quickly find committees.<br><br>You can search by <strong>type, deal, fund, location, date or participants</strong> to locate the committee you need.',
        position: 'left',
      },
      {
        element: '#committeeListTable',
        title: 'Committee List',
        intro:
          'This table displays <strong>all created committees</strong>.<br><br>It provides key information such as the <strong>type, fund, date, location and associated deals</strong>.',
        position: 'top',
      },
      {
        element: '#committeeActionsButtons',
        title: 'Committee Actions',
        intro:
          'These buttons allow you to <strong>manage a committee</strong>.<br><br>You can <strong>edit it, access additional options, view audit history or delete it</strong> depending on your permissions.',
        position: 'left',
      },
    ],
  },
  committeeCreation: {
    steps: [
      {
        title: 'Welcome To Committee Creation',
        intro:
          'In this form you can <strong>configure a new committee</strong> by defining its main information.<br><br>Fill in the required fields and save to create the committee.',
        position: 'bottom',
      },
      {
        element: '#committeeMeetingType',
        title: 'Meeting Type',
        intro:
          'Select the <strong>type of committee</strong> such as COD, COPRO or CI.<br><br>This determines the purpose of the meeting.',
        position: 'bottom',
      },
      {
        element: '#committeeMeetingDate',
        title: 'Meeting Date',
        intro: 'Choose the <strong>date of the committee meeting</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeLocation',
        title: 'Location',
        intro: 'Specify the <strong>location where the committee will take place</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeParticipants',
        title: 'Participants',
        intro: 'Add the <strong>participants involved in this committee</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeFund',
        title: 'Fund',
        intro: 'Select the <strong>fund associated with this committee</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeDeal',
        title: 'Deal',
        intro: 'Link the committee to the <strong>relevant deal</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeDocumentsUpload',
        title: 'Documents',
        intro: 'Upload <strong>committee documents or notes</strong> related to the meeting.',
        position: 'top',
      },
      {
        element: '#saveCommitteeButton',
        title: 'Save Committee',
        intro: 'Click here to <strong>save and create the committee</strong>.',
        position: 'top',
      },
    ],
  },
  editCommittee: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Edit Committee</strong> tutorial.<br><br>' +
          'This page allows you to <strong>review, update and manage all information</strong> related to an existing committee meeting, including agenda topics, participants, documents and follow-up actions.',
        position: 'top',
      },

      {
        element: '#committeeForm',
        title: 'Committee Information',
        intro:
          'In this section you can review and update the <strong>main information of the committee meeting</strong>, such as the meeting type, date and related entities.',
        position: 'top',
      },

      {
        element: '#committeeMeetingType',
        title: 'Meeting Type',
        intro: 'Select or update the <strong>type of committee meeting</strong> depending on the meeting category.',
        position: 'bottom',
      },

      {
        element: '#committeeDate',
        title: 'Meeting Date',
        intro: 'Modify the <strong>date of the committee meeting</strong> if the schedule changes.',
        position: 'bottom',
      },

      {
        element: '#committeeEntities',
        title: 'Related Entities',
        intro:
          'Define or update the <strong>entities related to the committee</strong> such as the deal, fund, company or meeting location.',
        position: 'top',
      },

      {
        element: '#committeeDocuments',
        title: 'Committee Documents',
        intro:
          'Upload or manage the <strong>documents related to this committee meeting</strong>, such as reports or presentation materials.',
        position: 'top',
      },

      {
        element: '#committeeMainInfoSection',
        title: 'Main Committee Overview',
        intro:
          'This section summarizes the <strong>core information of the committee</strong> including meeting details, date, location and associated entities.',
        position: 'top',
      },

      {
        element: '#committeeAgendaSection',
        title: 'Committee Agenda',
        intro:
          'The agenda contains the <strong>discussion topics and decisions</strong> addressed during the committee meeting.',
        position: 'top',
      },

      {
        element: '#editAgendaTopic',
        title: 'Edit Agenda Topic',
        intro:
          'Click here to <strong>edit the selected agenda topic</strong>, including its decision, description or attachments.',
        position: 'left',
      },

      {
        element: '#committeeParticipantsSection',
        title: 'Participants',
        intro:
          'Manage the <strong>participants involved in the committee meeting</strong> and ensure all required members are included.',
        position: 'top',
      },

      {
        element: '#addCommitteeParticipant',
        title: 'Add Participant',
        intro: 'Click here to <strong>add a new participant</strong> to the committee.',
        position: 'left',
      },

      {
        element: '#committeeDocumentsSection',
        title: 'Discussion Materials',
        intro:
          'This section contains the <strong>documents and materials used during the committee discussion</strong>.',
        position: 'top',
      },

      {
        element: '#committeeTopicForm',
        title: 'Agenda Topic Form',
        intro: 'Use this form to define or update the <strong>discussion topic presented to the committee</strong>.',
        position: 'top',
      },

      {
        element: '#committeeTopicTitle',
        title: 'Topic Title',
        intro: 'Enter the <strong>title of the agenda topic</strong> to clearly identify the subject discussed.',
        position: 'bottom',
      },

      {
        element: '#committeeTopicDeal',
        title: 'Linked Deal',
        intro:
          'Select the <strong>deal associated with this agenda topic</strong> if the discussion concerns a specific investment opportunity.',
        position: 'bottom',
      },

      {
        element: '#committeeTopicDescription',
        title: 'Topic Description',
        intro: 'Provide additional <strong>details, context or notes</strong> related to the agenda topic.',
        position: 'top',
      },

      {
        element: '#committeeFollowUpSection',
        title: 'Committee Follow-Ups',
        intro:
          'This section tracks the <strong>decisions taken and follow-up actions</strong> resulting from the committee meeting.',
        position: 'bottom',
      },

      {
        element: '#addFollowUpBtn',
        title: 'Add Follow-Up',
        intro: 'Click here to create a <strong>new follow-up action</strong> based on a committee decision.',
        position: 'left',
      },

      {
        element: '#committeeFollowUpsTable',
        title: 'Follow-Ups List',
        intro:
          'This table displays all <strong>committee follow-up actions</strong>, including discussions, decisions and attachments.',
        position: 'top',
      },

      {
        element: '#followUpActions',
        title: 'Follow-Up Actions',
        intro: 'Use these buttons to <strong>edit, delete or view the audit history</strong> of a follow-up.',
        position: 'left',
      },

      {
        element: '#committeeSignatureSection',
        title: 'Committee Signatures',
        intro:
          'This section records the <strong>signatures of committee members</strong> validating the meeting decisions.',
        position: 'bottom',
      },

      {
        element: '#addCommitteeSignature',
        title: 'Add Signature',
        intro: 'Click here to add the <strong>signature of a committee participant</strong>.',
        position: 'left',
      },

      {
        element: '#committeeSignatureTable',
        title: 'Signature List',
        intro: 'Review the <strong>list of committee member signatures</strong> associated with this meeting.',
        position: 'top',
      },

      {
        element: '#signatureActions',
        title: 'Signature Actions',
        intro: 'Use these buttons to <strong>edit, delete or view the audit history</strong> of a signature.',
        position: 'left',
      },

      {
        element: '#committeePresenceSection',
        title: 'Presence Forms',
        intro:
          'This section manages the <strong>presence forms of non-permanent committee participants</strong> attending the meeting.',
        position: 'bottom',
      },

      {
        element: '#addPresenceFormButton',
        title: 'Add Presence Form',
        intro:
          'Click here to <strong>create a presence form</strong> for a participant attending the committee meeting.',
        position: 'left',
      },

      {
        element: '#presenceFormsTable',
        title: 'Presence Forms List',
        intro: 'View all <strong>presence forms linked to this committee</strong>.',
        position: 'top',
      },

      {
        element: '#presenceFormActions',
        title: 'Presence Form Actions',
        intro: 'Use these buttons to <strong>edit or manage the presence forms</strong>.',
        position: 'left',
      },

      {
        element: '#committeeFooterSection',
        title: 'Finalize Changes',
        intro:
          'Once all updates are completed, click <strong>Save</strong> to apply the changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
    ],
  },
  committeeTopic: {
    steps: [
      {
        element: '#committeeTopicForm',
        title: 'Agenda Topic Form',
        intro: 'Use this form to <strong>create or update an agenda topic</strong>.',
        position: 'top',
      },
      {
        element: '#committeeTopicTitle',
        title: 'Topic Title',
        intro: 'Enter the <strong>title of the discussion topic</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeTopicDeal',
        title: 'Related Deal',
        intro:
          'Select the <strong>deal associated with this topic</strong> if the discussion concerns a specific investment opportunity.',
        position: 'bottom',
      },
      {
        element: '#committeeTopicDescription',
        title: 'Topic Description',
        intro:
          'Provide additional <strong>details, context or notes</strong> related to the agenda topic to help participants understand the discussion.',
        position: 'top',
      },
      {
        element: '#saveTopic',
        title: 'Save or Cancel',
        intro:
          'Once the information is completed, click <strong>Save</strong> to record the agenda topic or <strong>Cancel</strong> to discard the changes.',
        position: 'top',
      },
    ],
  },
  committeeMember: {
    steps: [
      {
        title: 'Welcome To Committee Members',
        intro:
          'In this section you can <strong>manage the members of the committee</strong>.<br><br>' +
          'Define members, voting rights and assign committee titles.',
        position: 'top',
      },
      {
        element: '#viewHistoryBtn',
        title: 'View History',
        intro: 'Click here to <strong>review the history of changes</strong> made to the committee members.',
        position: 'bottom',
      },
      {
        element: '#committeeMembersTable',
        title: 'Members Management',
        intro:
          'This table allows you to <strong>manage committee members</strong>.<br><br>' +
          'You can configure <strong> membership, voting rights, and committee titles</strong> for each participant.',
        position: 'top',
      },
      {
        element: '#saveMembers',
        title: 'Save Changes',
        intro:
          'After updating the members information, click <strong>Save</strong> to apply your changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
    ],
  },
  auditHistory: {
    steps: [
      {
        title: 'Welcome To History',
        intro:
          'This page allows you to <strong>track the history of changes</strong> made to the entity.<br><br>' +
          'You can see <strong>who made a change, when it occurred, and what was modified</strong>.',
        position: 'top',
      },
      {
        element: '#auditHistoryTable',
        title: 'Revision History',
        intro:
          'This table displays the <strong>list of revisions</strong>.<br><br>' +
          'Each row shows the <strong>revision type, the user who made the change, and the date of the modification</strong>.',
        position: 'top',
      },
      {
        element: '#viewVersionBtn',
        title: 'View Revision Details',
        intro:
          'Click this button to <strong>view the details of a specific revision</strong> and inspect the recorded values.',
        position: 'left',
      },
    ],
  },

  committeeFollowUp: {
    steps: [
      {
        title: 'Welcome To Committee Follow-Up',
        intro:
          'This form allows you to <strong>record the actions and decisions</strong> resulting from a committee meeting.<br><br>',
        position: 'top',
      },
      {
        element: '#followUpAddDecision',
        title: 'Decision',
        intro: 'Enter the <strong>decision or action</strong> agreed during the committee meeting.',
        position: 'bottom',
      },
      {
        element: '#followUpOwners',
        title: 'Owners',
        intro: 'Select the <strong>persons responsible</strong> for executing this follow-up action.',
        position: 'bottom',
      },
      {
        element: '#followUpDeadlines',
        title: 'Deadlines',
        intro: 'Define the <strong>initial and updated deadlines</strong> for completing the action.',
        position: 'top',
      },
      {
        element: '#followUpStatus',
        title: 'Status',
        intro: 'Set the <strong>current status of the follow-up</strong> to track progress.',
        position: 'bottom',
      },
      {
        element: '#followUpReminder',
        title: 'Reminder',
        intro:
          'Specify how many days before the deadline a <strong>reminder notification</strong> should be triggered.',
        position: 'bottom',
      },
      {
        element: '#followUpComment',
        title: 'Comment',
        intro: 'Add any <strong>additional notes or context</strong> related to the follow-up action.',
        position: 'top',
      },
      {
        element: '#saveButton',
        title: 'Save Follow-Up',
        intro: 'Click <strong>Save</strong> to record the follow-up.',
        position: 'top',
      },
    ],
  },
  committeeCondition: {
    steps: [
      {
        title: 'Welcome To Condition Follow-Up',
        intro:
          'This form allows you to <strong>define conditions resulting from a committee decision</strong>.<br><br>',
        position: 'top',
      },
      {
        element: '#conditionField',
        title: 'Condition',
        intro: 'Describe the <strong>condition that must be fulfilled</strong> following the committee decision.',
        position: 'bottom',
      },
      {
        element: '#conditionOwners',
        title: 'Owners',
        intro: 'Select the <strong>persons responsible</strong> for completing this condition.',
        position: 'bottom',
      },
      {
        element: '#conditionStatus',
        title: 'Status',
        intro: 'Define the <strong>current status of the condition</strong> to track its progress.',
        position: 'bottom',
      },
      {
        element: '#conditionComment',
        title: 'Comment',
        intro: 'Add any <strong>additional information or notes</strong> related to this condition.',
        position: 'top',
      },
      {
        element: '#saveCondition',
        title: 'Save Condition',
        intro: 'Click <strong>Save</strong> to record the condition.',
        position: 'top',
      },
    ],
  },
};
