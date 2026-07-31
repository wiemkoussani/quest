app.factory('ParameterResources', ['$resource', 'ROOT', function($resource,ROOT){
	return {
		/**Configuration tree resource **/
		configurationTree : $resource(ROOT+'rest/erp/configurations/:criteria') 
	}
}])