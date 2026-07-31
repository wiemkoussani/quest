var app = angular.module('account');
app.factory('ResetPasswordResource', [ '$resource', function ($resource)
{
	
	return {
		resetPassword : $resource('/africinvest-erp/rest/public/resetPassword/:criteria')
	}
} ]);

