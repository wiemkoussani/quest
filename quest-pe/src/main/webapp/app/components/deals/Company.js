app.factory('Company',['DealsResources',function(DealsResources){
	function Company(companyData){
		if(companyData){
			this.setData(dealData);
		}
	}
	scope = this;
	Company.prototype = {
			setData : function(dealData){
				angular.extend(this, dealData);
			},
			getMeetingParameters:function(){
				return DealsResources.companyMeetingParameters.get().$promise;
			}, 
			getActionParameters : function(){
				return DealsResources.companyActionParameters.get().$promise; 
			}, 
			getActivityParameters : function(){
				return DealsResources.companyActivityParameters.get().$promise; 
			},
			getCompanyParameters : function(){
				return DealsResources.companyParameters.get().$promise; 
			},
			getCompanyByDealId : function(dealId){
				return DealsResources.companyByDealId.get({dealId:dealId}).$promise; 
			}, 
			saveDealCompany : function(dealId, company){
				if(company.identificationDate && company.identificationDate.getTime)
					company.identificationDate = company.identificationDate.getTime() ;
				if(company.incorporationDate && company.incorporationDate.getTime)
					company.incorporationDate = company.incorporationDate.getTime() ;
				if(company.dateOfStartOfActivity && company.dateOfStartOfActivity.getTime)
					company.dateOfStartOfActivity = company.dateOfStartOfActivity.getTime();
				
				if(company.asOfDate && company.asOfDate.getTime)
					company.asOfDate = company.asOfDate.getTime();
				
				return DealsResources.companyByDealId.save({dealId:dealId}, company).$promise;
			}, 
			getESGActionPlanParameters : function(){
				return DealsResources.companyESGActionPlanParameters.get().$promise;
			}, 
			saveESGActionPlan : function(dealId, esgActionPlan){
				if(esgActionPlan.plannedStartDate && esgActionPlan.plannedStartDate.getTime)
					esgActionPlan.plannedStartDate =esgActionPlan.plannedStartDate.getTime() ;
				
				if( esgActionPlan.plannedCompletionDate && esgActionPlan.plannedCompletionDate.getTime)
					esgActionPlan.plannedCompletionDate=esgActionPlan.plannedCompletionDate.getTime() ;
				
				if( esgActionPlan.reviewDate && esgActionPlan.reviewDate.getTime)
					esgActionPlan.reviewDate=esgActionPlan.reviewDate.getTime() ;
				
				return DealsResources.companyESGActionPlan.save({dealId:dealId}, esgActionPlan).$promise;
			}, 
			getESGActionPlanList : function(dealId,page,itemPerPage){
				return DealsResources.companyESGActionPlan.get({dealId:dealId,page : page, itemPerPage : itemPerPage}).$promise;
			},
			getCoInvestorParameters : function(){
				return DealsResources.companyCoInvestorParameters.get().$promise ; 
			}, 
			saveCoInvestor : function (dealId, coInvestor){
				return DealsResources.companyCoInvestor.save({dealId:dealId},coInvestor).$promise ; 
			},
			getCoInvestorList : function(dealId){
				return DealsResources.companyCoInvestor.query({dealId:dealId}).$promise ; 
			},
			removeCoInvestor : function (coInvestorId){
				return DealsResources.deleteCoInvestor.remove({coInvestorId : coInvestorId}).$promise;
			},
			saveDocuments : function(dealId,documents){
				return DealsResources.companyDocuments.save({id : dealId},documents).$promise; 
			},
			getDealCompanyDocuments : function(dealId){
				return DealsResources.companyDocuments.query({id : dealId}).$promise; 
			},
			
			//company financial and impacts save
			
			removeImpact : function (impactId){
				return DealsResources.deleteImpact.remove({impactId : impactId}).$promise;
			},
			saveFinancialClassic : function(dealId,financial){
				return DealsResources.companyFinancial.save({id : dealId,criteria : 'financialClassics'},financial).$promise; 
			},
			saveFinancialInsurance : function(dealId,financial){
				return DealsResources.companyFinancial.save({id : dealId,criteria : 'financialInsurances'},financial).$promise; 
			},
			saveFinancialBanking : function(dealId,financial){
				return DealsResources.companyFinancial.save({id : dealId,criteria : 'financialBankings'},financial).$promise; 
			},
			removeFinancial : function (financialId){
				return DealsResources.deleteFinancial.remove({financialId : financialId}).$promise;
			},
			getDealCompanyFinancials : function(dealId){
				return DealsResources.companyFinancial.query({criteria : 'allFinancials',id : dealId}).$promise; 
			},
			saveImpactBanking : function(impact){
				return DealsResources.companyImpact.save({criteria : 'impactBankings'},impact).$promise; 
			},
			saveImpactInsurance : function(impact){
				return DealsResources.companyImpact.save({criteria : 'impactInsurances'},impact).$promise; 
			},
			saveImpactClassic : function(impact){
				return DealsResources.companyImpact.save({criteria : 'impactClassics'},impact).$promise; 
			},
			getDealCompanyImpacts : function(dealId){
				return DealsResources.companyImpacts.query({id : dealId}).$promise; 
			},
			getContactList : function (dealId, page,itemPerPage){
				return DealsResources.companyContacts.get({dealId:dealId ,  page : page,itemPerPage : itemPerPage}).$promise ; 
			},
			getFinancialAndImpactParameters : function(dId){
				return DealsResources.financialAndImpactParameters.get({dealId: dId}).$promise ; 
			}, 
			//Fiche ESG
			saveFicheESG : function(dealId,ficheESG){
				return DealsResources.ficheESG.save({id : dealId,criteria : 'ficheESG'},ficheESG).$promise;
			},
			getFicheESG : function(dealId){
				return DealsResources.ficheESG.get({id : dealId, criteria : 'ficheESG'}).$promise;
			},
			getFicheESGParam : function(dealId){
				return DealsResources.fihceParameters.get({id : dealId}).$promise;
			},
			getEnhancementParameters : function(){
				return DealsResources.enhancementParameters.get().$promise;
			},
			getRiskRatingParameters : function(){
				return DealsResources.riskRatingParameters.get().$promise;
			},
			getCertificationParameters : function(dealId){
				return DealsResources.certificationParameters.get({id : dealId}).$promise;
			},
			getIncidentParameters : function(){
				return DealsResources.incidentParameters.get().$promise ; 
			},
			//----------------------------------------------------------------------
			getDealActivities : function(dealId){
				return DealsResources.companyActivities.query({id : dealId}).$promise;
			},
			saveActivity : function(activity){
				if(activity.introducedDate.getTime)
					activity.introducedDate = activity.introducedDate.getTime();
				return DealsResources.companyActivity.save(activity).$promise; 
			},
			getDealMeetings : function(dealId){
				return DealsResources.companyMeetings.query({id : dealId}).$promise;
			},
			saveMeeting : function(dealId,meeting){
				if(meeting.meetingDate.getTime)
					meeting.meetingDate = meeting.meetingDate.getTime();
				return DealsResources.companyMeeting.save({id : dealId},meeting).$promise; 
			},
			getDealActions : function(dealId){
				return DealsResources.companyActions.query({id : dealId}).$promise;
			},
			saveAction : function(dealId,action){
				if(action.actionDate.getTime)
					action.actionDate = action.actionDate.getTime();
				return DealsResources.companyAction.save({id : dealId},action).$promise; 
			},
			getAlertParameters : function(){
				return DealsResources.companyAlertParameters.get().$promise ; 
			},
			saveAlert : function(dealId, alert){
				if(alert.startDate && alert.startDate.getTime)
					alert.startDate = alert.startDate.getTime() ; 
				if(alert.endDate && alert.endDate.getTime)
					alert.endDate = alert.endDate.getTime() ; 
				return DealsResources.companyAlert.save({dealId:dealId}, alert).$promise ; 
			}, 
			getAlertList : function(dealId,page,itemPerPage,displayAlertsParam){
				return DealsResources.companyAlert.get({dealId:dealId,page : page, itemPerPage : itemPerPage,displayAlertsParam:displayAlertsParam }).$promise ; 
			},
			getReceivableParameters : function(){
				return DealsResources.companyReceivableParameters.get().$promise ; 
			},
			saveReceivable : function(dealId,receivable){
				if(receivable.invoiceDate && receivable.invoiceDate.getTime)
					receivable.invoiceDate = receivable.invoiceDate.getTime() ; 
				if(receivable.paymentDate && receivable.paymentDate.getTime)
					receivable.paymentDate = receivable.paymentDate.getTime() ;
				return DealsResources.companyReceivable.save({dealId:dealId}, receivable).$promise ; 
			},
			getReceivableList : function(dealId,page,itemPerPage,displayReceivablesParam){
				return DealsResources.companyReceivable.get({dealId:dealId,page : page, itemPerPage : itemPerPage,displayReceivablesParam:displayReceivablesParam}).$promise ; 
			},
			//Shareholder
			getShareholderParameters : function(){
				return DealsResources.companyShareholderParameters.get().$promise ; 
			}, 
			saveShareholder : function(dealId,shareholder){
				if(shareholder.shareholder.date && shareholder.shareholder.date.getTime)
					shareholder.shareholder.date = shareholder.shareholder.date.getTime() ; 
				return DealsResources.companyShareholder.save({id : dealId}, shareholder).$promise;
			},
			getShareholdersList : function(dealId){
				return DealsResources.companyShareholder.query({id : dealId}).$promise;
			},
			deleteShareholding : function(shareholdingId){
				return DealsResources.shareholding.remove({shareholdingId : shareholdingId}).$promise;
			},
			removeShareholding : function (shareholdingId){
				return DealsResources.deleteShareholding.remove({shareholdingId : shareholdingId}).$promise;
			},
			//shareholdingStats
			getShareholdingStats : function(dealId){
				return DealsResources.companyShareholdingStats.get({id : dealId}).$promise;
			},
			saveShareholdingStats : function(dealId,shareholdingStats){
				return DealsResources.companyShareholdingStats.save({id : dealId}, shareholdingStats).$promise;
			},
			//Affiliate
			saveAffiliate : function(dealId,affiliate){
				if(affiliate.activityDate && affiliate.activityDate.getTime)
					affiliate.activityDate = affiliate.activityDate.getTime(); 
				return DealsResources.companyAffiliate.save({id : dealId}, affiliate).$promise;
			},
			
			getAffiliatesList: function (dealId){
				return DealsResources.companyAffiliate.query({id : dealId}).$promise;
			},
			getAffiliatesParameters : function(){
				return DealsResources.companyAffiliateParameters.get().$promise;
			},
			
			//Governance
			getGovernanceMembersList : function (dealId){
				return DealsResources.companyGovernance.get({id:dealId}).$promise;
			},
			getGovernanceParameters : function(){
				return DealsResources.companyGovernanceParameters.get().$promise;
			},
			saveCommitteeMember : function(dealId, member){
				if(member.startDate && member.startDate.getTime)
					member.startDate = member.startDate.getTime() ;
				if(member.endDate && member.endDate.getTime)
					member.endDate = member.endDate.getTime() ;
				return DealsResources.companyGovernance.save({id : dealId}, member).$promise;
			},
			removeMeeting : function (meetingId){
				return DealsResources.deleteMeetings.remove({meetingId : meetingId}).$promise;
			}, 
			removeAction : function (actionId){
				return DealsResources.deleteActions.remove({actionId : actionId}).$promise;
			},
			removeActivity : function (activityId){
				return DealsResources.deleteActivities.remove({activityId : activityId}).$promise;
			},
			removeDocument : function (dealId,documentId){
				return DealsResources.deleteDealCompanyDocument.remove({dealId : dealId,documentId : documentId}).$promise;
			},
	};
	return Company ;
}]);