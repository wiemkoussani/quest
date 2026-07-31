app.factory('CrmResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		currentRoles : $resource(ROOT+'rest/erp/roles/currentRoles'),
		/**Other company resources **/
		otherCompany : $resource(ROOT+'rest/erp/otherCompanies/:id') ,
		otherCompanyParameters :  $resource(ROOT+'rest/erp/otherCompanies/parameters/'),
		
		/**	Activity resources **/
		activity : $resource(ROOT+'rest/erp/activities/:id'), 
		activityParameters  : $resource(ROOT+'rest/erp/activities/parameters'), 
		activityType  : $resource(ROOT+'rest/erp/activities/activityType'), 
		activityRelatedToParameters  : $resource(ROOT+'rest/erp/activities/relatedTo/parameters',{word:"@word"}), 
		deleteActivity : $resource(ROOT+'rest/erp/activities/remove/:activityId'),
		
		/**	Contact resources 	**/
		contact : $resource(ROOT+'rest/erp/contacts/:id'), 
		contactOperation : $resource(ROOT+'rest/erp/contacts/:criteria/:id'), 
		contactParameters : $resource(ROOT+'rest/erp/contacts/parameters'), 
		contactRelationParameters   : $resource(ROOT+'rest/erp/contacts/relations/parameters'), 
		mailValidation   : $resource(ROOT+'rest/erp/contacts/testMailValidation'),
		contactFilterParameters : $resource(ROOT+'rest/erp/contacts/filterParameters' ),
		contactFiltered : $resource(ROOT+'rest/erp/contacts/filteredContacts' ),
		contactEmployedByParameters : $resource(ROOT+'rest/erp/contacts/employedBy/parameters',{word:"@word"} ),
		contactCSV: $resource(ROOT+'rest/erp/contacts/csv/:documentId'),	
		verifieExistence : $resource(ROOT+'rest/erp/contacts/verifieExistence/:contactId'),
		deleteContact : $resource(ROOT+'rest/erp/contacts/remove/:contactId'),
		documentDownload : $resource(ROOT+'rest/erp/files/download/:documentId'),
		exportFilteredContacts : $resource(ROOT+'rest/erp/contacts/exportFilteredContacts'),
		exportAllContacts : $resource(ROOT+'rest/erp/contacts/exportAllContacts'),
		contactsByFirstLetter : $resource(ROOT+'rest/erp/contacts/contactByFirstLetter'),
		
		/***	Africinvest Entity 	***/
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsTagsFunds',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompanies : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompanies',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),
		africinvestEntityContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/contactsUsers',{word:"@word"}),
		africinvestEntityUsers : $resource(ROOT+'rest/erp/africinvestEntity/users',{word:"@word"}),
		afEntityFoundContacts : $resource(ROOT+'rest/erp/africinvestEntity/foundContacts',{word:"@word"}),
		afEntityFoundUsers : $resource(ROOT+'rest/erp/africinvestEntity/foundUsers',{word:"@word"}),
		africinvestEntity : $resource(ROOT+'rest/erp/africinvestEntity/:id'),
		africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsFundsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),
		
		/**** Investor ****/
		investors : $resource(ROOT+'rest/erp/investors/:criteria/:userId',{criteria:"@criteria",userId:"@userId"},{'update': { method:'PUT'}}),
		
		/**** Dashboard ***/
		dashboard : $resource(ROOT+'rest/erp/dashboard'),
	}
}])