export const INTRO_CONFIG_DOCUMENT = {
  document: {
    steps: [
      {
        title: 'Welcome to Document Management',
        intro:
          'This module allows you to <strong>manage and organize documents</strong> in Quest.<br>' +
          'Upload, search, and access documents while keeping track of their <strong>versions and history</strong>.',
        position: 'top',
      },
      {
        element: '#documentCategoryTree',
        title: 'Document Categories',
        intro:
          'Browse all <strong>document categories</strong> in this tree.<br>' +
          'Categories help you <strong>organize and navigate documents efficiently</strong>.',
        position: 'right',
      },
      {
        element: '#categorySelectionItem',
        title: 'Select Category',
        intro:
          'Select a <strong>category</strong> using the checkbox.<br>' +
          'This will <strong>load related documents</strong> in the right panel.',
        position: 'right',
      },
      {
        element: '#emptyDocumentState',
        title: 'Empty State',
        intro: 'No category is selected yet.<br>' + 'Choose a category to <strong>display its documents</strong>.',
        position: 'top',
      },
      {
        element: '#addDocument',
        title: 'Add Document',
        intro: 'Upload a <strong>new document</strong>.<br>' + 'Attach files and store them for easy access.',
        position: 'left',
      },

      {
        element: '#documentSpeedDial',
        title: 'Options',
        intro: 'Access additional actions like <strong>exporting</strong> or other document-related operations.',
        position: 'left',
      },
      {
        element: '#documetsFilter',
        title: 'Filter Documents',
        intro:
          'Use filters to <strong>refine your results</strong>.<br>' +
          'Filter by <strong>related items, categories, or years</strong> to quickly find relevant documents.',
        position: 'left',
      },
      {
        element: '#allDocuments',
        title: 'Documents Table',
        intro:
          'View all <strong>documents in a structured table</strong>.<br>' +
          'Review key information such as <strong>name, categories, related items, and description</strong>.' +
          'Use the search bar to <strong>locate documents</strong> using relevant details.',
        position: 'top',
      },
      {
        element: '#documentActionButtons',
        title: 'Document Actions',
        intro:
          'Manage each <strong>document</strong>.<br>' + 'Edit, view versions, delete, or access additional options.',
        position: 'left',
      },
    ],
  },
  documentVersions: {
    steps: [
      {
        title: 'Welcome to Version Management',
        intro:
          'This section allows you to <strong>manage document versions</strong>.<br>' +
          'Track updates, view previous versions, and download files to ensure <strong>full traceability</strong>.',
        position: 'top',
      },
      {
        element: '#addVersionButton',
        title: 'Add Version',
        intro:
          'Click here to <strong>upload a new version</strong> of the document.<br>' +
          'Each version is stored with its <strong>upload date and history</strong>.',
        position: 'left',
      },
      {
        element: '#versionsTable',
        title: 'Versions Table',
        intro:
          'All document versions are displayed in a <strong>structured table</strong>.<br>' +
          'You can view key details such as <strong>file name and upload date</strong> to easily track changes over time.',
        position: 'top',
      },
      {
        element: '#versionActions',
        title: 'Version Actions',
        intro:
          'Manage each <strong>version</strong> using these actions.<br>' +
          'You can <strong>view</strong> or <strong>download</strong> a specific version instantly.',
        position: 'left',
      },
    ],
  },
  documentViewer: {
    steps: [
      {
        title: 'Welcome To Document Viewer',
        intro:
          'Preview your <strong>documents directly</strong> in this area.<br>' +
          'Supported formats include <strong>PDF, Excel, Word, images, and more</strong>.',
        position: 'top',
      },
      {
        element: '#documentViewerContainer',
        title: 'Document Viewer',
        intro:
          'Preview your <strong>documents directly</strong> in this area.<br>' +
          'Supported formats include <strong>PDF, Excel, Word, images, and more</strong>.',
        position: 'top',
      },

      {
        element: '#sheetSelectorContainer',
        title: 'Select Sheet',
        intro:
          'For Excel files with multiple sheets, choose a <strong>sheet</strong> to display its content.<br>' +
          'Switch between sheets to explore different data.',
        position: 'left',
      },

      {
        element: '#documentLoadingState',
        title: 'Loading Document',
        intro:
          'The document is currently <strong>loading</strong>.<br>' +
          'Please wait while the preview is being prepared.',
        position: 'top',
      },

      {
        element: '#documentContent',
        title: 'Document Content',
        intro:
          'View the <strong>content of your document</strong> here.<br>' +
          'Depending on the file type, this may include tables, text, images, or slides.',
        position: 'top',
      },

      {
        element: '#unsupportedFileState',
        title: 'Unsupported Format',
        intro:
          'This file type cannot be previewed.<br>' +
          'You can still <strong>download the file</strong> to view it locally.',
        position: 'top',
      },
    ],
  },
  editdocument: {
    steps: [
      {
        title: 'Welcome to Document Management',
        intro: 'This guide will help you <strong>upload or edit a document</strong> and manage its information.',
        position: 'top',
      },
      {
        element: '#formdocument',
        title: 'Document Form',
        intro:
          'Use this form to <strong>upload a new document or edit its details</strong>, including file name, year, categories, description and related entities.',
        position: 'top',
      },
      {
        element: '#localFile',
        title: 'Upload Document',
        intro: 'Upload documents by <strong>dragging files here</strong> or selecting them from your computer.',
        position: 'top',
      },
      {
        element: '#driveFile',
        title: 'Google Drive Upload',
        intro:
          'Click here to upload from Google Drive<br><em>Configure first in <strong>Administration &gt; Third-party APIs</strong></em>',
        position: 'top',
      },
      {
        element: '#documentRelatedTo',
        title: 'Related To',
        intro:
          'Link this document to <strong>contacts, companies or deals</strong>.<br>' +
          'This helps organize and retrieve documents easily.',
        position: 'top',
      },
      {
        element: '#documentSmartFill',
        title: 'Smart Fill',
        intro:
          'Automatically extract <strong>year, categories and summary</strong> from the document.<br>' +
          'Save time and improve data accuracy.',
        position: 'top',
      },
      {
        element: '#savedocument',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to store the document and its information.',
        position: 'top',
      },
    ],
  },
  updateFile: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for update file module in Quest',
        position: 'top',
      },
    ],
  },
  expiryDate: {
    steps: [
      {
        title: 'Welcome to Expiry Date Management',
        intro: 'Define an <strong>expiry date</strong> for the document and set <strong>notifications</strong>.<br>',
        position: 'top',
      },
      {
        element: '#expiryDateFieldset',
        title: 'Expiry Date',
        intro:
          'Set when the document <strong>expires</strong>.<br>' +
          'Choose how many days before you want to be <strong>notified</strong>.',
        position: 'top',
      },
      {
        element: '#expiryDatePeriodicityFieldset',
        title: 'Periodicity',
        intro:
          'Set how often this document should <strong>repeat</strong>.<br>' +
          'You can define it in <strong>years, months, weeks or days</strong>.',
        position: 'top',
      },
      {
        element: '#expiryDateFooter',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to apply changes or <strong>Cancel</strong> to discard.',
        position: 'top',
      },
    ],
  },
};
