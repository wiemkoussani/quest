app.factory('DealsResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/***	companyAndDeal resources	***/
		companyAndDealParameters :  $resource(ROOT+'rest/erp/companiesAndDeals/parameters') ,
		countryList :  $resource(ROOT+'rest/erp/companiesAndDeals/regionSubregionCountry',{word:"@word"}) ,
		companyAndDeal : $resource(ROOT+'rest/erp/companiesAndDeals/:id'),
		
		/***	deal resources	***/
		dealsGrid :  $resource(ROOT+'rest/erp/deals',{page:"@page"}) ,
		dealParameters : $resource(ROOT+'rest/erp/deals/parameters'),
		summarizedDealParameters : $resource(ROOT+'rest/erp/deals/summarizedParameters/:companyId'),
		
		dealTeamParameters : $resource(ROOT+'rest/erp/deals/dealTeam/parameters'),
		dealTeam : $resource(ROOT+'rest/erp/deals/dealTeam',{id:"@id"}),
		dealDetails : $resource(ROOT+'rest/erp/deals/dealDetails',{id:"@id"}),
		dealCashflows : $resource(ROOT+'rest/erp/deals/fund/:fundId/company/:companyId'),
		dealCompany : $resource(ROOT+'rest/erp/deals/:id/company'),
		dealCompanyName: $resource(ROOT+'rest/erp/deals/:id/companyName'),
		dealExitOutlook: $resource(ROOT+'rest/erp/deals/:id/exitOutlook'),
		dealExit: $resource(ROOT+'rest/erp/deals/:id/getExitOutlook'),
		dealExitTerm: $resource(ROOT+'rest/erp/deals/:id/exitTerm'),
		exitTerm: $resource(ROOT+'rest/erp/deals/:id/getExitTerm'),
		exitTermParameter: $resource(ROOT+'rest/erp/deals/exitTermParameter'),
		dealExitTypes: $resource(ROOT+'rest/erp/deals/exitTypes'),
		dealHistory: $resource(ROOT+'rest/erp/deals/history/:id'),
		exportAllDeals: $resource(ROOT+'rest/erp/deals/exportAllDeals'),
		exportFilteredDeals: $resource(ROOT+'rest/erp/deals/exportFilteredDeal'),
		fieldToValidate : $resource(ROOT+'rest/erp/deals/fieldToValidate/:dealId'),
		fieldToValidateParameters : $resource(ROOT+'rest/erp/deals/fieldToValidateParameters'),
		impactFilterParmeters : $resource(ROOT+'rest/erp/impacts/impactsParameter'),
		impactFiltered : $resource(ROOT+'rest/erp/impacts/filtredImpacts'),
		print : $resource(ROOT+'rest/erp/deals/:dealId/disbursementSheetPrinter'),
		
		dealChecklist : $resource(ROOT+'rest/erp/deals/:id/checkLists'),
		deadDeals : $resource(ROOT+'rest/erp/deals/dead',{page:"@page"}),
		activeDeals : $resource(ROOT+'rest/erp/deals/active',{page:"@page"}),
		filterParameter : $resource(ROOT+'rest/erp/deals/filterParameters'),
		filteredDeals : $resource(ROOT+'rest/erp/deals/filteredDeals',{page:"@page"}),
		dealById : $resource(ROOT+'rest/erp/deals/dealById/:id'),
		verifieExistence : $resource(ROOT+'rest/erp/deals/verifieExistenceDeal/:dealId/verifieExistenceCompany',{companyId:"companyId"}),
		deleteDeal : $resource(ROOT+'rest/erp/deals/remove/:dealId'),		
		deleteDealCompanyDocument : $resource(ROOT+'rest/erp/dealCompany/:dealId/document/:documentId'),		
		/***	company		****/
		// Activities and meeting
		companyMeetingParameters :  $resource(ROOT+'rest/erp/companies/meetings/parameters'),
		companyActionParameters  : $resource(ROOT+'rest/erp/companies/actions/parameters'),
		companyActivities : $resource(ROOT+'rest/erp/dealCompany/:id/activities'),
		companyActivity : $resource(ROOT+'rest/erp/dealCompany/activity'),
		
		companyMeetings : $resource(ROOT+'rest/erp/dealCompany/:id/meetings'),
		companyMeeting : $resource(ROOT+'rest/erp/dealCompany/:id/meeting'),
		
		companyActions : $resource(ROOT+'rest/erp/dealCompany/:id/actions'),
		companyAction : $resource(ROOT+'rest/erp/dealCompany/:id/action'),
		deleteMeetings : $resource(ROOT+'rest/erp/companies/removeMeeting/:meetingId'),	
		deleteActions : $resource(ROOT+'rest/erp/dealCompany/removeAction/:actionId'),
		deleteActivities : $resource(ROOT+'rest/erp/dealCompany/removeActivity/:activityId'),
		// About the deal
		companyParameters : $resource(ROOT+'rest/erp/parameters/companyParameters'),
		companyByDealId :  $resource(ROOT+'rest/erp/dealCompany/:dealId'),
		//Esg action plan
		companyESGActionPlanParameters : $resource(ROOT+'rest/erp/parameters/esgActionPlan'), 
		companyESGActionPlan : $resource(ROOT+'rest/erp/dealCompany/:dealId/esgActionPlan'), 
		deleteActionPlan : $resource(ROOT+'rest/erp/portfolios/removeActionPlan/:actionPlanId'),
		//Co-investor
		companyCoInvestorParameters : $resource(ROOT+'rest/erp/parameters/coInvestor'),
		companyCoInvestor : $resource(ROOT+'rest/erp/dealCompany/:dealId/coInvestor'),
		deleteCoInvestor : $resource(ROOT+'rest/erp/dealCompany/removeCoInvestor/:coInvestorId'),
		//Alert
		companyAlertParameters : $resource(ROOT+'rest/erp/parameters/alert'),
		companyAlert : $resource(ROOT+'rest/erp/dealCompany/:dealId/alert'),
		deleteAlert : $resource(ROOT+'rest/erp/portfolios/removeAlert/:alertId'),
		//Receivable
		companyReceivableParameters : $resource(ROOT+'rest/erp/parameters/receivable'),
		companyReceivable : $resource(ROOT+'rest/erp/dealCompany/:dealId/receivable'),
		deleteReceivable : $resource(ROOT+'rest/erp/portfolios/removeReceivable/:receivableId'),
		//Documents
		companyDocuments :  $resource(ROOT+'rest/erp/dealCompany/:id/documents',{},{
			save:{
				method: 'POST',
				isArray:true
			}
		}),

		//Financial And Impact save
		deleteImpact : $resource(ROOT+'rest/erp/impacts/removeImpact/:impactId'),
		companyFinancial :  $resource(ROOT+'rest/erp/financials/byDeal/:id/:criteria'),
		companyImpact :  $resource(ROOT+'rest/erp/impacts/:id/:criteria'),
		
		financialAndImpactParameters :  $resource(ROOT+'rest/erp/parameters/financialAndImpact',{dealId:"dealId"}),
		deleteFinancial: $resource(ROOT+'rest/erp/dealCompany/removeFinancial/:financialId'),
		companyImpacts: $resource(ROOT+'rest/erp/impacts/:id/impacts'),

		//About the company
		companyParameters : $resource(ROOT+'rest/erp/parameters/companyParameters'),
		//Contact
		companyContacts : $resource(ROOT+'rest/erp/dealCompany/:dealId/contacts'),
		//Fich esg
		ficheESG : $resource(ROOT+'rest/erp/dealCompany/:id/:criteria'),
		ficheESGParameter : $resource(ROOT+'rest/erp/parameters/:id/ficheParameters'),
		/*********************************************************************/
		enhancementParameters : $resource(ROOT+'rest/erp/parameters/enhancement'),
		riskRatingParameters :  $resource(ROOT+'rest/erp/parameters/riskRating'),
		certificationParameters :  $resource(ROOT+'rest/erp/parameters/:id/certification'),
		incidentParameters :  $resource(ROOT+'rest/erp/parameters/incident'),
		fihceParameters: $resource(ROOT+'rest/erp/parameters/:id/ficheParameters'),
		/*********************************************************************/
		//Shareholder
		companyShareholder : $resource(ROOT+'rest/erp/companyShareholding/:id/shareholder'),
		companyShareholderParameters :$resource(ROOT+'rest/erp/parameters/shareholder'),
		shareholding :  $resource(ROOT+'rest/erp/dealCompany/companyShareholding/:shareholdingId'),
		deleteShareholding : $resource(ROOT+'rest/erp/companyShareholding/removeShareholding/:shareholdingId'),
		//ShareholdingStats
		companyShareholdingStats : $resource(ROOT+'rest/erp/companyShareholding/:id/shareholdingStats'),
		//Governance && committee Member
		companyGovernance: $resource(ROOT+'rest/erp/dealCompany/:id/committeeMember'),
		companyGovernanceParameters : $resource(ROOT+'rest/erp/dealCompany/governance/parameters'),
		deleteCommitteMembership : $resource(ROOT+'rest/erp/dealCompany/removeCommitteMembership/:committeId'),
		//Affiliate
		companyAffiliate : $resource(ROOT+'rest/erp/dealCompany/:id/affiliate'),
		companyAffiliateParameters : $resource(ROOT+'rest/erp/parameters/affiliate'),
		deleteAffiliate : $resource(ROOT+'rest/erp/dealCompany/removeAffiliate/:affiliateId'),
		

		
		/***	contact		***/
		contactParameters : $resource(ROOT+'rest/erp/contacts/parameters'), 
		mailValidation   : $resource(ROOT+'rest/erp/contacts/testMailValidation'), 
		contact : $resource(ROOT+'rest/erp/contacts/:id'), 
		
		/**Other company resources **/
		otherCompany : $resource(ROOT+'rest/erp/otherCompanies/:id') ,
		otherCompanyParameters :  $resource(ROOT+'rest/erp/otherCompanies/parameters/'),
		
		/** financial resources **/
		financial : $resource(ROOT+'rest/erp/financials/:id') ,
		financialExixtenceCheck : $resource(ROOT+'rest/erp/financials/checkIfFinancialExist',{dealId:"@dealId", financialTypeId: "@financialTypeId", year:"@year"}) ,
		//financial banking
		financialBanking : $resource(ROOT+'rest/erp/financials/financialBanking/:id') ,
		//financialInsurance
		financialInsurance : $resource(ROOT+'rest/erp/financials/financialInsurance/:id') ,
		//financial Classic
		financialClassic : $resource(ROOT+'rest/erp/financials/financialClassic/:id') ,
		
		/*** Imppact  ***/
		impact : $resource(ROOT+'rest/erp/impacts/:id') ,
		impactsByDeal : $resource(ROOT+'rest/erp/impacts/:id/impacts'),
		impactExistenceCheck: $resource(ROOT+'rest/erp/impacts/checkIfImpactDataExist', {dealId: "@dealId", year:"@year"}) , 
		//impact classic
		impactClassic : $resource(ROOT+'rest/erp/impacts/impactClassic/:id') ,
		// impact banking 
		impactBanking : $resource(ROOT+'rest/erp/impacts/impactBanking/:id') ,
		// impact insurance 
		impactInsurance : $resource(ROOT+'rest/erp/impacts/impactInsurance/:id') ,
		
		impactIndicators : $resource(ROOT+'rest/erp/impacts/companyIndicators/:dealId') ,
		
		

		/** global search **/ 
		globalSearch : $resource(ROOT+'rest/erp/globalSearch/',{word:"@word"}),
		
		/***	Activity	***/
		activityParameters  : $resource(ROOT+'rest/erp/activities/parameters'), 
		activityType  : $resource(ROOT+'rest/erp/activities/activityType'), 
		
		/***	AfricinvestEntity	***/
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsTagsFunds',{word:"@word"}),
		africinvestEntityInvestorsContacts : $resource(ROOT+'rest/erp/africinvestEntity/investorsContacts',{word:"@word"}),
		
		
		africinvestEntityInvestorsCompaniesOtherCompanies : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompanies',
				{word:"@word"}),
		
		
		africinvestEntityCompaniesOtherCompaniesContacts : $resource(ROOT+'rest/erp/africinvestEntity/companiesOtherCompaniesContacts',
				{word:"@word"}),
		africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsFundsCompaniesOtherCompaniesContactsUsers',
				{word:"@word"}),
		africinvestEntityFunds : $resource(ROOT+'rest/erp/africinvestEntity/funds',{word:"@word"}),
		africinvestEntityCompanies : $resource(ROOT+'rest/erp/africinvestEntity/companies',{word:"@word"}),
		africinvestEntityUsers : $resource(ROOT+'rest/erp/africinvestEntity/users',{word:"@word"}),
		afEntityFoundContacts : $resource(ROOT+'rest/erp/africinvestEntity/foundContacts',{word:"@word"}),
		afEntityFoundUsers : $resource(ROOT+'rest/erp/africinvestEntity/foundUsers',{word:"@word"}),
		africinvestEntityContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/contactsUsers',{word:"@word"}),
		
		/****	DealProcess		****/
		dealProcessComplianceCheckList : $resource(ROOT+'rest/erp/process/:id/complianceCheckList'),
		dealProcessSigningChecklist: $resource(ROOT+'rest/erp/process/:id/sigingCheckList'),
		dealProcessDisbursementChecklist: $resource(ROOT+'rest/erp/process/:id/disbursementCheckList'),
		dealProcessExitCheckList : $resource(ROOT+'rest/erp/process/:id/exitCheckList'),
		
		dealProcessStatusModificationRequest : $resource(ROOT+'rest/erp/process/:dealId/statusModificationRequest',{reasonOfRejection: "@reasonOfRejection"}),
		fieldsValidation : $resource(ROOT+'rest/erp/process/:dealId/fieldsValidation'),
		
		
		/**** 	CheckList 		****/
		complianceCheckList : $resource(ROOT+'rest/erp/process/complianceCheckList/:checkListId'),
		sigingCheckList : $resource(ROOT+'rest/erp/process/sigingCheckList/:checkListId'),
		disbursementChecklist : $resource(ROOT+'rest/erp/process/disbursementCheckList/:checkListId'),
		exitCheckList : $resource(ROOT+'rest/erp/process/exitCheckList/:checkListId'),
		checkListParameters :  $resource(ROOT+'rest/erp/process/:dealId/checkListParameters'),
		
		/****	ON HOLD Mode ****/
		pauseCurrentStatus: $resource(ROOT+'rest/erp/process/pauseCurrentStatus/:id', {reasonOfRejection: "@reasonOfRejection"}),
		goBackToCurrentStatus: $resource(ROOT+'rest/erp/process/goBackToCurrentStatus/:id'),
		
		/**** team Defined Validation**/
		teamValidation   : $resource(ROOT+'rest/erp/deals/testDealTeamValidation', {dealId: "@dealId"}), 

		/**Fund Cashflow resource **/
		fundCashflow : $resource(ROOT+'rest/erp/fundCashflows/:criteria/:id'),
		deleteFundCashflow : $resource(ROOT+'rest/erp/fundCashflows/remove/:fundCashflowId'),
	}
}])