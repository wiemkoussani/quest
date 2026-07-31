app.factory('UserManagementResources',['$resource', 'ROOT', function($resource,ROOT){
	return{
		userManagement : $resource(ROOT+'rest/erp/users/:criteria/:userId',{criteria:"@criteria",userId:"@userId"},
				{
		    'update': { method:'PUT'
		    	}}),
		roles : $resource(ROOT+'rest/erp/roles/:criteria' , null,{
		    'update': { method:'PUT'
	    	}}),
	    files : $resource(ROOT+'rest/erp/files/upload',null,{
	    	'create': {
                method: 'POST',
                transformRequest: angular.identity,
                headers: {'Content-Type':undefined, enctype :'multipart/form-data'}
            }}),
    		mailValidation   : $resource(ROOT+'rest/erp/contacts/testMailValidation'), 
    		usernameValidation   : $resource(ROOT+'rest/erp/users/validateUsername'),
    		roleValidation   : $resource(ROOT+'rest/erp/users/validateRoleName'),
    		investorPortalUser : $resource(ROOT+'rest/erp/users/newInvestorUser'),
    		users : $resource(ROOT+'rest/erp/users/users'),
    		investorUsers : $resource(ROOT+'rest/erp/users/investors'),
    		companyPortalUser : $resource(ROOT+'rest/erp/users/newCompanyUser'),
    		companyUsers : $resource(ROOT+'rest/erp/users/companies'),
    		verifieExistence : $resource(ROOT+'rest/erp/users/verifieExistence/:userId'),
    		deleteUser : $resource(ROOT+'rest/erp/users/remove/:userId'),
    		
    		/**	Africinvest resource	**/
    		afEntityInvestors : $resource(ROOT+'rest/erp/africinvestEntity/foundInvestors',{word:"@word"}),
    		africinvestEntityCompanies : $resource(ROOT+'rest/erp/africinvestEntity/companies',{word:"@word"}),
	 }
}])