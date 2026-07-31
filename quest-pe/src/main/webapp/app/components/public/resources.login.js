var app = angular.module('account');
app.factory('Account', [ '$resource', function ($resource)
{
	return $resource('/africinvest-erp/erp/account/unlockUserAccount/');
} ]);