app.factory('RedirectionFactory',['$resource', 'ROOT', '$window',function($resource,ROOT,$window){ 
	var redirectionFactory = {};
	
	redirectionFactory.redirectToEditImpactPage = function(dealId,entityId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/esg/addImpact?id="+dealId+"&impactId="+entityId;
		return $window.open(link);
	}
	
	redirectionFactory.redirectToEditFinancialPage = function(dealId,entityId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/addFinancial?id="+dealId+"&financialId="+entityId;
		return $window.open(link);
	}
	
	redirectionFactory.redirectToAddFinancialPage = function(dealId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/addFinancial?id="+dealId;
		return location.href = link;
	}
	
	redirectionFactory.redirectToAddImpactPage = function(dealId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/esg/addImpact?id="+dealId;
		return location.href = link;
	}
	
	redirectionFactory.redirectToAboutTheDeal = function(entityId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/profile/aboutTheDeal?id="+entityId;
		//return	$window.open(link);
		return	location.href = link;
	}
	
	redirectionFactory.redirectToDeals = function() {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/deals";
		return	location.href = link;
	}
	
	
	redirectionFactory.redirectToGlobalSearch = function(word) {
		var link = ROOT+"rest/erp/search/searchIndex.html#/globalSearch?word="+word;
		return	location.href = link;
	}
	
	redirectionFactory.redirectToContactDetails = function(contact) {
		var link = ROOT+"rest/erp/crm/crmIndex.html#/contactDetails?id="+contact.id;
		return	location.href = link;
	}
	
	redirectionFactory.redirectToInvestorDetails = function(investor) {
		var link = ROOT+"rest/erp/investor/investorsIndex.html#/investorManagement/profile/main?id="+investor.id;
		return	location.href = link;
	}
	
	redirectionFactory.redirectToFundDetails = function(fund) {
		var link = ROOT+"rest/erp/fund/fundsIndex.html#/fundDetails/profile?id="+fund.id;
		return	location.href = link;
	}
	
	redirectionFactory.redirectFromDealContactsToContactDetailsPage = function(contactId, dealId){
		var link = "../crm/crmIndex.html#/contactDetails?id="+contactId+"&dealId="+dealId ;
		$window.open(link);
	}
	
	redirectionFactory.redirectToDealContactsPage = function(dealId){
		var link = "../deals/dealsIndex.html#/dealsManagements/profile/contacts?id="+dealId ;
		location.href = link;
	} 
	
	redirectionFactory.redirectFromDealContactsToAddContactPage = function(companyId, dealId){
		var link = "../crm/crmIndex.html#/addContact?companyId="+companyId+"&dealId="+ dealId;
		location.href = link;
	}
	
	redirectionFactory.redirectToNotifications = function(){
		var link =ROOT+"rest/erp/notification/notificationIndex.html#/notifications";
		location.href = link;
	}
	
	
	
	redirectionFactory.redirectToComplianceChecklist = function(dealId){
		var link =ROOT+"rest/erp/deals/dealsIndex.html#/checklist/complianceChecklist?id="+dealId;		
		location.href = link;
	}
	
	redirectionFactory.redirectToSigningChecklist=function(dealId){
		var link =ROOT+"rest/erp/deals/dealsIndex.html#/checklist/signingChecklist?id="+dealId;		
		location.href = link;
	}
	
	redirectionFactory.redirectToDisbursementChecklist = function(dealId,foDealId){
		var link;
		if(foDealId == null){
			link = ROOT+"rest/erp/deals/dealsIndex.html#/checklist/disbursementChecklist?id="+dealId;
		}
		else{
			link = ROOT+"rest/erp/deals/dealsIndex.html#/checklist/disbursementChecklist?id="+dealId + "&foId=" + foDealId;
		}
		location.href = link;
	}
	
	redirectionFactory.redirectToExitChecklist = function(dealId){
		var link =ROOT+"rest/erp/deals/dealsIndex.html#/checklist/exitChecklist?id="+dealId;		
		location.href = link;
	}
	
	redirectionFactory.redirectToAboutDeal=function(dealId){
		var link =ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/profile/aboutTheDeal?id="+dealId;		
		location.href = link;
	}
	
	redirectionFactory.redirectToChecklistInTasksModule = function(requestId, checklistId,type){
		var link ;
		if(requestId){
			if(type == "COMPLIANCECHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/complianceChecklist?requestId="+requestId+"&id="+checklistId;		
			}else if(type == "SIGINGCHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/signingChecklist?requestId="+requestId+"&id="+checklistId;		
			}else if(type == "DISBURSEMENTCHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/disbursementChecklist?requestId="+requestId+"&id="+checklistId;
			}else if(type == "EXITCHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/exitChecklist?requestId="+requestId+"&id="+checklistId;
			}
		}else{
			if(type == "COMPLIANCECHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/complianceChecklist?id="+checklistId;		
			}else if(type == "SIGINGCHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/signingChecklist?id="+checklistId;	
			}else if(type == "DISBURSEMENTCHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/disbursementChecklist?id="+checklistId;
			}else if(type == "EXITCHECKLIST"){
				link =ROOT+"rest/erp/tasks/tasksIndex.html#/exitChecklist?id="+checklistId;
			}
		}
		location.href = link;
	}
	
	redirectionFactory.redirectFromDealToChecklistInTasksModule = function(dealId, checklistId,type){
		var link ;
		if(type == "COMPLIANCECHECKLIST"){
			link =ROOT+"rest/erp/tasks/tasksIndex.html#/complianceChecklist?dealId="+dealId+"&id="+checklistId;		
		}else if(type == "SIGINGCHECKLIST"){
			link =ROOT+"rest/erp/tasks/tasksIndex.html#/signingChecklist?dealId="+dealId+"&id="+checklistId;		
		}else if(type == "DISBURSEMENTCHECKLIST"){
			link =ROOT+"rest/erp/tasks/tasksIndex.html#/disbursementChecklist?dealId="+dealId+"&id="+checklistId;
		}else if(type == "EXITCHECKLIST"){
			link =ROOT+"rest/erp/tasks/tasksIndex.html#/exitChecklist?dealId="+dealId+"&id="+checklistId;
		}
		$window.open(link);
	}
	
	redirectionFactory.redirectToMyTasks = function(){
		var link =ROOT+"rest/erp/tasks/tasksIndex.html#/tasks";		
		location.href = link;
	}
	
	redirectionFactory.redirectToInvestementCashflows = function(dealId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/investmentAndCashflows?id="+dealId;
		return location.href = link;
	}
	
	redirectionFactory.redirectToFundRaisingDetails = function(fundId,fundRaisingId){
		var link = ROOT+"rest/erp/fund/fundsIndex.html#/fundDetails/fundsRaising/addFundRaising/profile?id="+fundId+"&fundRaisingId="+fundRaisingId;
		//location.href = link;
		$window.open(link);
	}
	
	redirectionFactory.redirectToFundRaisingProfile = function(fundId){
		var link = ROOT+"rest/erp/fund/fundsIndex.html#/fundDetails/fundsRaising/addFundRaising/profile?id="+fundId;
		location.href = link;
	}
	
	redirectionFactory.redirectToAllFinancialComparator = function(){
		var link = ROOT+"rest/erp/portfolio/portfolioIndex.html#/financialComparators";
		location.href = link;
	}
	
	redirectionFactory.redirectToPortfolioFinancial = function(comparatorId){
		var link = ROOT+"rest/erp/portfolio/portfolioIndex.html#/financials?comparatorId="+comparatorId;
		location.href = link;
	}
	
	redirectionFactory.redirectFromInvestorContactsToAddContactPage = function(investorId){
		var link = ROOT+"rest/erp/crm/crmIndex.html#/addContact?investorId="+investorId;
		location.href = link;
	}
	
	redirectionFactory.redirectToInvestorContactsPage = function(investorId){
		var link = ROOT+"rest/erp/investor/investorsIndex.html#/investorManagement/contacts/allContacts?id="+investorId ;
		location.href = link;
	} 
	
	redirectionFactory.redirectFromInvestorContactsToContactDetails = function(contactId,investorId) {
		var link = ROOT+"rest/erp/crm/crmIndex.html#/contactDetails?id="+contactId+"&investorId="+investorId;
		return	$window.open(link);
	}
	
	redirectionFactory.redirectToShareholdersAndGovernance = function(dealId) {
		 var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/profile/shareholdersAndGovernance?id="+dealId;
		 location.href = link;
	}
	redirectionFactory.redirectFromExitStartedToExitOutlook = function(dealId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/exitOutlook?id="+dealId;
		return	location.href = link;
	}
	redirectionFactory.redirectToAllFROpportunities = function(fundRaisingId){
		var link = ROOT+"rest/erp/fund/fundsIndex.html#/fundDetails/fundsRaising/fundRaising?id="+fundRaisingId;
		location.href = link;
	}
	
	redirectionFactory.redirectToDuplicatedImpactPage = function(dealId,entityId) {
		var link = ROOT+"rest/erp/deals/dealsIndex.html#/dealsManagements/esg/addImpact?id="+dealId+"&impactId="+entityId+"&temporary=true";
		return location.href = link;
	}
	
	redirectionFactory.redirectFromResetDefaultPasswordToLoginPage = function() {
		var link =ROOT+"login.html";
		return	location.href = link;
	}
	
	redirectionFactory.redirectToSpvProfile = function(entityId) {
		var link = ROOT+"rest/erp/portfolio/portfolioIndex.html#/spv/profile?id="+entityId;
		return	location.href = link;
	}

	redirectionFactory.redirectToEditSpvFinancialPage = function(spvId,entityId) {
		var link = ROOT+"rest/erp/portfolio/portfolioIndex.html#/spv/addSpvFinancial?id="+spvId+"&financialId="+entityId;
		return location.href = link;
	}
	
	redirectionFactory.redirectToAddSpvFinancialPage = function(spvId) {
		var link = ROOT+"rest/erp/portfolio/portfolioIndex.html#/spv/addSpvFinancial?id="+spvId;
		return location.href = link;
	}
	return redirectionFactory;
}])