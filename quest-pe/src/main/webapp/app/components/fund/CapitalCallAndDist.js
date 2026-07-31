app.factory('CapitalCallAndDist',['FundResources',function(FundResources){
	
	function CapitalCallAndDist(capitalCallAndDistData){
		if(capitalCallAndDistData){
			this.setData(capitalCallAndDistData);
		}
	};
	
	CapitalCallAndDist.prototype ={
			 	getCapitalCallParameters : function() {
	                return FundResources.capitalCallAndDist.get({criteria:'parameters'}).$promise;
	            },
	            getCapitalCallAndDistsByPage : function(page){
					return FundResources.capitalCallAndDist.get({page : page}).$promise;
				},
				saveCapitalCallAndDist : function(capitalCallAndDist){
					if(capitalCallAndDist.date.getTime)
						capitalCallAndDist.date = capitalCallAndDist.date.getTime();
					return FundResources.capitalCallAndDist.save(capitalCallAndDist).$promise;
				},
				getCapitalCallAndDist : function(capitalCallAndDistId){
					return FundResources.capitalCallAndDist.get({criteria : capitalCallAndDistId}).$promise;
				},
	            getCapitalCallAndDistByFundId : function(fundId,page,itemPerPage){
					return FundResources.capitalCallAndDist.get({criteria : 'fundId',id : fundId,page : page,itemPerPage:itemPerPage}).$promise;
				},
				removeCapitalCallAndDist : function (capitalCallAndDistId){
					return FundResources.deleteCapitalCallAndDist.remove({capitalCallAndDistId : capitalCallAndDistId}).$promise;
				},
				getFilteredCapitalCallAndDist : function(filter,page, itemsPerPage){
	            	return FundResources.filteredCapitalCallAndDist.save({page : page, itemsPerPage : itemsPerPage},filter ).$promise;
	            },
	            exportAllCapitalCallAndDists : function(){
	            	return FundResources.exportAllCapitalCallAndDists.save().$promise;
	            },
	            exportFilteredCapitalCallAndDists : function(filter){
	            	return FundResources.exportFilteredCapitalCallAndDists.save(filter).$promise;
	            },
	}
	
	return CapitalCallAndDist;
	
}])