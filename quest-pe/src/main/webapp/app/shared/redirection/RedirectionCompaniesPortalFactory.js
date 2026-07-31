app.factory('RedirectionCompaniesPortalFactory',['$resource', 'ROOT',function($resource,ROOT){ 
	var redirectionFactory = {};
	
	redirectionFactory.redirectToFinancials = function(entityId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/financials?id="+entityId;
		return	location.href = link;
	}
	redirectionFactory.redirectToImpacts = function(entityId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/impacts?id="+entityId;
		return	location.href = link;
	}
	redirectionFactory.redirectToAddFinancialPage = function(dealId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/addFinancial?id="+dealId;
		return location.href = link;
	}
	redirectionFactory.redirectToEditFinancialPage = function(dealId,entityId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/addFinancial?id="+dealId+"&financialId="+entityId;
		return location.href = link;
	}
	redirectionFactory.redirectToEditFinancialPage = function(dealId,entityId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/addFinancial?id="+dealId+"&financialId="+entityId;
		return location.href = link;
	}
	redirectionFactory.redirectToAddImpactPage = function(dealId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/addImpact?id="+dealId;
		return location.href = link;
	}
	redirectionFactory.redirectToEditImpactPage = function(dealId,entityId) {
		var link = ROOT+"rest/portals/companiesPortal/companiesPortalIndex.html#/addImpact?id="+dealId+"&impactId="+entityId;
		return location.href = link;
	}
	
	return redirectionFactory;
	
}])