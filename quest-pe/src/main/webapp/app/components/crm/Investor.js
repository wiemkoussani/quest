app.factory('Investor',['CrmResources',function(CrmResources){
	function Investor(InvestorData){
		if (InvestorData){
			this.setData(InvestorData);
		}
	}
	
	Investor.prototype={
			setData : function(InvestorData){
				angular.extend(this,InvestorData);
			},
			getInvestor : function(investorId){
				return CrmResources.investors.get({criteria : investorId}).$promise;
			},
	};
	return Investor;
}])