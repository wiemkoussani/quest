app.factory('Deal',['DealsResources', function(DealsResources){
	function Deal (dealData){
		if(dealData){
			this.setData(dealData);
		}
	};
	scope = this;
	Deal.prototype = {
			setData : function(dealData){
				angular.extend(this, dealData);
			},
			getDealsByPage : function(page,itemPerPage,sortParam){
            	return DealsResources.dealsGrid.get({page : page, itemPerPage : itemPerPage, sortParam : sortParam}).$promise;
            }, 
            getDealParameters : function(){
            	return DealsResources.dealParameters.get().$promise ;
            }, 
            getSummarizedDealParameters : function(cId){
            	return DealsResources.summarizedDealParameters.get({companyId : cId}).$promise ;
            }, 
            getDealTeamParameters : function(){
            	return DealsResources.dealTeamParameters.get().$promise ;
            }, 
            saveDealTeam:function (dealId, dealTeam){
            	return DealsResources.dealTeam.save({id:dealId},dealTeam).$promise ;
            },
            getDealTeam : function (dealId){
            	return DealsResources.dealTeam.get({id:dealId}).$promise ;
            },
            getDealDetails : function(id){
            	return DealsResources.dealDetails.get({id:id}).$promise ;
            },
            saveDealDetails : function(id, deal){
            	if(deal.asOfDate && deal.asOfDate.getTime)
            		deal.asOfDate = deal.asOfDate.getTime() ; 
            	if(deal.icApprovalDate && deal.icApprovalDate.getTime)
            		deal.icApprovalDate = deal.icApprovalDate.getTime();
            	if(deal.coInvIcApprovalDate && deal.coInvIcApprovalDate.getTime)
            		deal.coInvIcApprovalDate = deal.coInvIcApprovalDate.getTime();
            	return DealsResources.dealDetails.save({id:id}, deal).$promise;
            },
            getDealInvestementsAndCashflows : function(fId,cId){
            	return DealsResources.dealCashflows.query({fundId : fId, companyId : cId}).$promise ;
            },
            getCompany : function(dealId){
            	return DealsResources.dealCompany.get({id:dealId}).$promise ;
            },
            getCompanyName : function(dealId){
            	return DealsResources.dealCompanyName.get({id:dealId}).$promise ;
            },
            getDealCheckLists : function(dealId){
            	return DealsResources.dealChecklist.query({id:dealId}).$promise ;
            },
            saveExitOutlook : function(dealId,exit){
            	return DealsResources.dealExitOutlook.save({id:dealId},exit).$promise ;
            },
            getExitOutlook : function(dealId){
            	return DealsResources.dealExit.get({id:dealId}).$promise ;
            },
            saveExitTerm : function(dealId,exit){
            	return DealsResources.dealExitTerm.save({id:dealId},exit).$promise ;
            },
            getExitTerm : function(dealId){
            	return DealsResources.exitTerm.get({id:dealId}).$promise ;
            },
            getExitTermParameters : function(){
            	return DealsResources.exitTermParameter.get().$promise ;
            },
            getExitTypes : function(){
            	return DealsResources.dealExitTypes.query().$promise ;
            },
            validateDefinedTeam : function(dealId){
            	return DealsResources.teamValidation.get({id : dealId}).$promise ;
            },
            getDeadDeals : function(page,itemPerPage){
            	return DealsResources.deadDeals.get({page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getActiveDeals : function(page,itemPerPage){
            	return DealsResources.activeDeals.get({page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getFilterParameters : function(){
            	return DealsResources.filterParameter.get().$promise ;
            },
            getFilteredDeals : function(page,filter,itemsPerPage){
            	return DealsResources.filteredDeals.save({page : page, itemsPerPage : itemsPerPage},filter).$promise ;
            },
            getDealById : function(id){
            	return DealsResources.dealById.get({id:id}).$promise ;
            },
            getDealHistory : function(dealId){
            	return DealsResources.dealHistory.get({id:dealId}).$promise ;
            },
            verifieDealAndCompanyExistence : function (dealId, companyId){
				return DealsResources.verifieExistence.get({dealId : dealId,companyId : companyId}).$promise;
			},
			removeDeal : function (dealId){
				return DealsResources.deleteDeal.remove({dealId : dealId}).$promise;
			}, 
			removeAlert : function (alertId){
				return DealsResources.deleteAlert.remove({alertId : alertId}).$promise;
			},  
			removeReceivable : function (receivableId){
				return DealsResources.deleteReceivable.remove({receivableId : receivableId}).$promise;
			},  
			removeActionPlan : function (actionPlanId){
				return DealsResources.deleteActionPlan.remove({actionPlanId : actionPlanId}).$promise;
			},
			removeCommitteMembership : function (committeId){
				return DealsResources.deleteCommitteMembership.remove({committeId : committeId}).$promise;
			},
			removeAffiliate : function (affiliateId){
				return DealsResources.deleteAffiliate.remove({affiliateId : affiliateId}).$promise;
			},
			exportAllDeals : function(){
            	return DealsResources.exportAllDeals.save().$promise ;
            },
            exportFilteredDeals : function(filter){
            	return DealsResources.exportFilteredDeals.save(filter).$promise ;
            },
            getFieldsToValidate : function(dealId){
            	return DealsResources.fieldToValidate.get({dealId : dealId}).$promise ;
            },
            getFieldsToValidateParameters : function(){
            	return DealsResources.fieldToValidateParameters.get().$promise ;
            },
            saveFieldsToValidate : function(fields){
            	return DealsResources.fieldToValidate.save(fields).$promise ;
            },
            printDisbursementSheet : function(dealId,attachement){
            	return DealsResources.print.save({dealId:dealId},attachement).$promise ;
            },
	}
	return Deal ;
}] )