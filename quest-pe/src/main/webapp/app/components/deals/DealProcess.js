app.factory('DealProcess',['DealsResources',function(DealsResources){
	function DealProcess(dealProcessData){
		if(dealProcessData){
			this.setData(dealProcessData);
		}
	};
	DealProcess.prototype = {
			setData : function(dealProcessData){
				angular.extend(this, dealProcessData);
			},
			postComplianceCheckList : function(dealId,complianceCheckList){
				if(complianceCheckList.complianceIssuesDate && complianceCheckList.complianceIssuesDate.getTime)
					complianceCheckList.complianceIssuesDate = complianceCheckList.complianceIssuesDate.getTime() ;  
				if(complianceCheckList.clearanceDate && complianceCheckList.clearanceDate.getTime)
					complianceCheckList.clearanceDate = complianceCheckList.clearanceDate.getTime();
				return DealsResources.dealProcessComplianceCheckList.save({id : dealId}, complianceCheckList).$promise ; 
			},
			postSigingCheckList : function(dealId,sigingCheckList){
				return DealsResources.dealProcessSigningChecklist.save({id : dealId},sigingCheckList).$promise ;
			},
			postDisbursementChecklist: function(dealId,disbursementChecklist){
				if(disbursementChecklist.dropDeadDate && disbursementChecklist.dropDeadDate.getTime)
					disbursementChecklist.dropDeadDate = disbursementChecklist.dropDeadDate.getTime() ;
				return DealsResources.dealProcessDisbursementChecklist.save({id : dealId},disbursementChecklist).$promise ;
			},
			postExitCheckList : function(dealId,exitCheckList){
				return DealsResources.dealProcessExitCheckList.save({id : dealId},exitCheckList).$promise ;
			},
			
			postStatusModificationRequest : function(dealId, newStatus,reasonOfRejection){
				return DealsResources.dealProcessStatusModificationRequest.save({dealId:dealId, requestedStatus: newStatus, 
					reasonOfRejection:reasonOfRejection},{}).$promise; 
			},
			
			getComplianceCheckList : function(checkListId){
				return DealsResources.complianceCheckList.get({checkListId:checkListId}).$promise ;
			},
			getSigingCheckList : function(checkListId){
				return DealsResources.sigingCheckList.get({checkListId:checkListId}).$promise ;
			},
			getDisbursementCheckList : function(checkListId){
				return DealsResources.disbursementChecklist.get({checkListId:checkListId}).$promise ;
			},
			getExitCheckList : function(checkListId){
				return DealsResources.exitCheckList.get({checkListId:checkListId}).$promise ;
			},
			goToOnHoldMode : function(dealId,reasonOfRejection){
				return DealsResources.pauseCurrentStatus.save({id:dealId, reasonOfRejection:reasonOfRejection},{}).$promise ;
			},
			exitFromOnHoldMode : function(dealId){
				return DealsResources.goBackToCurrentStatus.save({id:dealId},{}).$promise ;
			},
			getCheckListParameters : function(dealId){
				return DealsResources.checkListParameters.get({dealId:dealId}).$promise ;
			},
			isfieldsValidated : function(dealId,dealStatus){
				return DealsResources.fieldsValidation.save({dealId:dealId,requestedStatus : dealStatus},{}).$promise ;
			},
	}
	
	return DealProcess;
}])
