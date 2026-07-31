app.factory('InvestorsResources',['$resource', 'ROOT', function($resource,ROOT){
	return{


		    	
		/**	Contact resources 	**/
		investor : $resource(ROOT+'rest/erp/investors/:id'),
		contactOperation : $resource(ROOT+'rest/erp/contacts/:criteria/:id'), 
		summarizedContactParameters : $resource(ROOT+'rest/erp/contacts/parameters'), 
		mailValidation   : $resource(ROOT+'rest/erp/contacts/testMailValidation'), 

		/***	investor	***/
		investors : $resource(ROOT+'rest/erp/investors/:criteria/:userId',{criteria:"@criteria",userId:"@userId"},{'update': { method:'PUT'}}),
		
		investorsParameters : $resource(ROOT+'rest/erp/investors/profile/parameters'),   
		vehiculeParameters : $resource(ROOT+'rest/erp/investors/vehicule/parameters'),   
		fundRaisingParameters : $resource(ROOT+'rest/erp/investors/fundRaising/parameters',{investorId:"@investorId"}),   
		relationParameters : $resource(ROOT+'rest/erp/investors/relation/parameters'),   
		bankAccountParameters : $resource(ROOT+'rest/erp/investors/bankAccount/parameters'),   
		contactParameters : $resource(ROOT+'rest/erp/investors/contact/parameters'),   
		vehicles : $resource(ROOT+'rest/erp/investors/:id/vehicles',{page:"@page"}), 
		deleteVehicle : $resource(ROOT+'rest/erp/investors/removeVehicle/:vehicleId'),
		verifieVehicleExistence: $resource(ROOT+'rest/erp/investors/verifieShareholdingVehicleExistence/:vehicleId'),
		bankAccounts : $resource(ROOT+'rest/erp/investors/:id/bankAccounts',{page:"@page"}), 
		activities : $resource(ROOT+'rest/erp/investors/:id/activities',{page:"@page"}), 
		activity : $resource(ROOT+'rest/erp/investors/activity'),
		vehicle : $resource(ROOT+'rest/erp/investors/:id/vehicle'), 
		bankAccount : $resource(ROOT+'rest/erp/investors/:id/bankAccount'), 
		fundContacts : $resource(ROOT+'rest/erp/investors/:id/fundContacts',{page:"@page"}), 
		fundContact : $resource(ROOT+'rest/erp/investors/:id/fundContact'), 
		contacts : $resource(ROOT+'rest/erp/investors/:id/contacts',{page:"@page"}), 
		fundRaisingOpportunities : $resource(ROOT+'rest/erp/investors/:id/fundRaisingOpportunities',{page:"@page"}), 
		fundRaisingActivities : $resource(ROOT+'rest/erp/investors/:id/fundRaisingActivities',{page:"@page"}),
		investorSummary : $resource(ROOT+'rest/erp/investors/:id/summary'),
		kyc : $resource(ROOT+'rest/erp/investors/:id/kyc'),
		kycs : $resource(ROOT+'rest/erp/investors/kyc/:id'),
		kycParameters : $resource(ROOT+'rest/erp/investors/kycParameters'), 
		kycDocument : $resource(ROOT+'rest/erp/investors/:id/documents',{},{
			save:{
				method: 'POST',
				isArray:true
			}
		}),
		deleteKycDocument : $resource(ROOT+'rest/erp/investors/:investorId/kycDocument/:documentId'), 
		verifieExistence : $resource(ROOT+'rest/erp/investors/verifieExistence/:investorId'),
		deleteInvestor : $resource(ROOT+'rest/erp/investors/remove/:investorId'),
		removeKycDocument : $resource(ROOT+'rest/erp/investors/removeKycDocument/:documentId'),
		prospecive : $resource(ROOT+'rest/erp/investors/prospectives'),
		current : $resource(ROOT+'rest/erp/investors/current'),
		exportAllInvestors : $resource(ROOT+'rest/erp/investors/exportAllInvestors'),
		exportFilteredInvestord : $resource(ROOT+'rest/erp/investors/exportFilteredInvestors'),
		
		/***	Africinvest Entity 	***/
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsTagsFunds',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompanies : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompanies',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsFunds',{word:"@word"}),
		africinvestEntityContacts : $resource(ROOT+'rest/erp/africinvestEntity/contacts',{word:"@word"}),
		africinvestEntityInvestors : $resource(ROOT+'rest/erp/africinvestEntity/investors',{word:"@word"}),
		africinvestEntity : $resource(ROOT+'rest/erp/africinvestEntity/:id'),
		afEntityContacts : $resource(ROOT+'rest/erp/africinvestEntity/foundContacts',{word:"@word"}),
		afEntityFunds : $resource(ROOT+'rest/erp/africinvestEntity/foundFunds',{word:"@word"}),
		africinvestEntityUsers : $resource(ROOT+'rest/erp/africinvestEntity/users',{word:"@word"}),
		afEntityFoundUsers : $resource(ROOT+'rest/erp/africinvestEntity/foundUsers',{word:"@word"}),
		africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsFundsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),
		africinvestEntityFunds : $resource(ROOT+'rest/erp/africinvestEntity/funds',{word:"@word"}),
		africinvestEntityOtherCompaniesContacts : $resource(ROOT+'rest/erp/africinvestEntity/otherCompaniesContacts',{word:"@word"}),

		/***	Activity	***/
		activityParameters  : $resource(ROOT+'rest/erp/activities/parameters'), 
		activityType  : $resource(ROOT+'rest/erp/activities/activityType'),
		deleteActivity : $resource(ROOT+'rest/erp/activities/remove/:activityId'),
		/**Fund Raising resource **/
		fundRaising : $resource(ROOT+'rest/erp/fundRaisings/:criteria/:id'),
		event : $resource(ROOT+'rest/erp/fundRaisings/events',{page:"@page"}),
		calendar : $resource(ROOT+'rest/erp/fundRaisings/events/calendar',{startDate:"@startDate"},{endDate:"@endDate"}),
		fundRaisingContacts : $resource(ROOT+'rest/erp/fundRaisings/contacts/:id',{page:"@page"}),
		fundRaisingActivityFiltered : $resource(ROOT+'rest/erp/fundRaisings/filteredFundRaisingActivity'),
	
		/**Other company resources **/
		otherCompany : $resource(ROOT+'rest/erp/otherCompanies/:id') ,
		otherCompanyParameters :  $resource(ROOT+'rest/erp/otherCompanies/parameters/'),

	}
		    
}])