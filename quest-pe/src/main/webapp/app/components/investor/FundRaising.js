app.factory('FundRaising',['InvestorsResources',function(InvestorsResources){
	
	function FundRaising(fundRaisingData){
		if(fundRaisingData){
			this.setData(fundRaisingData);
		}
	};
	
	FundRaising.prototype ={
			 	getFundRaisingParameters : function() {
	                return InvestorsResources.fundRaising.get({criteria:'parameters'}).$promise;
	            },
	            getFundRaisingByPage : function(page,itemPerPage){
					return InvestorsResources.fundRaising.get({page : page,itemPerPage :itemPerPage}).$promise;
				},
				removeFundRaising : function (fundRaisingId){
					return InvestorsResources.fundRaising.remove({criteria:'remove',id : fundRaisingId}).$promise;
				},
				saveFundRaising : function(fundRaising){
					return InvestorsResources.fundRaising.save(fundRaising).$promise;
				},
				getFundRaising : function(fundRaisingId){
					return InvestorsResources.fundRaising.get({criteria : fundRaisingId}).$promise;
				},
	            getFundRaisingByFundId : function(fundId){
					return InvestorsResources.fundRaising.query({criteria : 'fundId',id : fundId}).$promise;
				},
				getActionParameters : function(){
					return InvestorsResources.fundRaising.get({criteria : 'actionParameters'}).$promise;
				},
				getEventParameters : function(){
					return InvestorsResources.fundRaising.get({criteria : 'eventParameters'}).$promise;
				},
				saveEvent : function(event){
					return InvestorsResources.fundRaising.save({criteria : 'event'},event).$promise;
				},
				getEvents : function(page,itemPerPage){
					return InvestorsResources.event.get({page : page,itemPerPage :itemPerPage}).$promise;
				},
				getEventsBetweenDates : function(startDate,endDate){
					return InvestorsResources.calendar.query({startDate : startDate , endDate : endDate}).$promise;
				},
				getFundRaisingContacts : function(page,fundId,itemPerPage){
					return InvestorsResources.fundRaisingContacts.get({id : fundId,page : page,itemPerPage :itemPerPage}).$promise;
				},
				getFundRaisingExistance : function(fundId,investorId){
					return InvestorsResources.fundRaising.get({criteria : 'existFundRaising',fundId : fundId,investorId:investorId}).$promise;
				},
				getFilteredFundRaisingActivity : function(filter,page,itemPerPage){
			            return InvestorsResources.fundRaisingActivityFiltered.save({page : page,itemPerPage :itemPerPage},filter).$promise ;
			    },
	}
	
	return FundRaising;
	
}])