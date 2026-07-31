app.factory('FundRaising',['FundResources',function(FundResources){
	
	function FundRaising(fundRaisingData){
		if(fundRaisingData){
			this.setData(fundRaisingData);
		}
	};
	
	FundRaising.prototype ={
			 	getFundRaisingParameters : function() {
	                return FundResources.fundRaising.get({criteria:'parameters'}).$promise;
	            },
	            getFundRaisingByPage : function(page,itemPerPage,sortParam){
					return FundResources.fundRaising.get({page : page,itemPerPage :itemPerPage, sortParam : sortParam}).$promise;
				},
				saveFundRaising : function(fundRaising){
					return FundResources.fundRaising.save(fundRaising).$promise;
				},
				removeFundRaising : function (fundRaisingId){
					return FundResources.fundRaising.remove({criteria:'remove',id : fundRaisingId}).$promise;
				},
				removeEvent : function (eventId){
					return FundResources.deleteEvent.remove({eventId : eventId}).$promise;
				},
				getFundRaising : function(fundRaisingId){
					return FundResources.fundRaising.get({criteria : fundRaisingId}).$promise;
				},
	            getFundRaisingByFundId : function(fundId,page){
					return FundResources.fundRaising.get({criteria : 'fundId',id : fundId, page : page}).$promise;
				},
				getActionParameters : function(){
					return FundResources.fundRaising.get({criteria : 'actionParameters'}).$promise;
				},
				getEventParameters : function(){
					return FundResources.fundRaising.get({criteria : 'eventParameters'}).$promise;
				},
				saveEvent : function(event){
					return FundResources.fundRaising.save({criteria : 'event'},event).$promise;
				},
				getEvents : function(page,itemPerPage){
					return FundResources.event.get({page : page,itemPerPage :itemPerPage}).$promise;
				},
				getEventsBetweenDates : function(startDate,endDate){
					return FundResources.calendar.query({startDate : startDate , endDate : endDate}).$promise;
				},
				getFundRaisingExistance : function(fundId,investorId){
					return FundResources.fundRaising.get({criteria : 'existFundRaising',fundId : fundId,investorId:investorId}).$promise;
				},
				getFilterParameters : function(){
		            return FundResources.filterFundRaisingParameter.get().$promise ;
		        },
		        getFilteredFundRaising : function(filter,page,itemsPerPage){
		            return FundResources.fundRaisingFiltered.save({page : page,itemsPerPage :itemsPerPage},filter).$promise ;
		        },
		        getFilteredFundRaisingActivity : function(filter,page,itemPerPage){
		            return FundResources.filteredFundRaisingActivity.save({page : page,itemPerPage :itemPerPage},filter).$promise ;
		        },
		        exportFilteredFundRaising : function(filter){
		            return FundResources.exportFilteredFundRaising.save(filter).$promise ;
		        },
		        exportAllFundRaising : function(){
		            return FundResources.exportAllFundRaising.save().$promise ;
		        },
		        
				
	}
	
	return FundRaising;
	
}])