app.factory('GlobalSearch',['SearchResources', function(SearchResources){
	function GlobalSearch (searchData){
		if(searchData){
			this.setData(searchData);
		}
	};
	GlobalSearch.prototype = {
			getGlobalSearch : function(word,isPartial){
            	return SearchResources.globalSearch.get({word : word, isPartial:isPartial}).$promise;
            }, 
	}
	return GlobalSearch ;
}] )