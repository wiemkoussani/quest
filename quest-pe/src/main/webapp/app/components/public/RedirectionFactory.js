app.factory('RedirectionFactory',['$resource',function($resource){ 
	var redirectionFactory = {};
	redirectionFactory.redirectFromResetDefaultPasswordToLoginPage = function() {
		var link ="/africinvest-erp/v1/auth/login.html";
		return	location.href = link;
	}
	return redirectionFactory;
}])