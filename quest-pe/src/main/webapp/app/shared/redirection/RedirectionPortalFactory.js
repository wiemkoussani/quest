app.factory('RedirectionPortalFactory',['$resource', 'ROOT',function($resource,ROOT){ 
	var redirectionFactory = {};
	
	redirectionFactory.redirectToAboutTheDealPortal = function(entityId) {
		//var link = ROOT+"portals/investorPortal/investorPortalIndex.html#/aboutDealPortal?id="+entityId;
		var link = ROOT+"rest/portals/investorPortal/investorPortalIndex.html#/investorPortalDealsManagements/profile/aboutDealPortal?id="+entityId;
		return	location.href = link;
	}
	redirectionFactory.redirectToInvestementCashflows = function(dealId) {
		var link = ROOT+"rest/portals/investorPortal/investorPortalIndex.html#/investorPortalDealsManagements/investmentAndCashflows?id="+dealId;
		return location.href = link;
	}
	redirectionFactory.redirectToAboutTheDeal = function(entityId) {
		var link = ROOT+"rest/portals/investorPortal/investorPortalIndex.html#/investorPortalDealsManagements/profile/aboutDealPortal?id="+entityId;
		return	location.href = link;
	}
	return redirectionFactory;
	
}])