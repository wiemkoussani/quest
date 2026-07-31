app.factory('SearchResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/** global search **/ 
		globalSearch : $resource(ROOT+'rest/erp/globalSearches/',{word:"@word",isPartial:"@isPartial"})
	}
}])