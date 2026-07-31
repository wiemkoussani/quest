app.factory('DealProcess',['TasksResources',function(TasksResources){
	function DealProcess(dealProcessData){
		if(dealProcessData){
			this.setData(dealProcessData);
		}
	};
	DealProcess.prototype ={
			setData : function(dealProcessData){
				angular.extend(this, dealProcessData);
			},
			getComplianceCheckList : function(checkListId){
				return TasksResources.complianceCheckList.get({checkListId:checkListId}).$promise ;
			},
			getSigingCheckList : function(checkListId){
				return TasksResources.sigingCheckList.get({checkListId:checkListId}).$promise ;
			},
			getDisbursementCheckList : function(checkListId){
				return TasksResources.disbursementChecklist.get({checkListId:checkListId}).$promise ;
			},
			getExitCheckList : function(checkListId){
				return TasksResources.exitCheckList.get({checkListId:checkListId}).$promise ;
			},
			getMoreInformationRequests : function () {
				return TasksResources.getMoreInformationRequests.query().$promise;
			},
			getValidationRequests :function(){
				return TasksResources.validationRequests.query().$promise;
			},
			validateRequest : function(requestId){
				return TasksResources.validateRequest.get({reqId:requestId}).$promise;
			},
			rejectRequest : function(requestId, message){
				return TasksResources.rejectRequest.save({reqId:requestId},message).$promise;
			}, 
			postMoreInformationRequest :function(requestId,comment,mirId){
				return TasksResources.moreInformationRequest.save({validationId:requestId,mirId:mirId},comment).$promise;
			},
			answerToMoreInformationRequest :function(requestId,textAnswer){
				return TasksResources.answerToMoreInformationRequest.save({reqId:requestId},textAnswer).$promise;
			}, 
			getCheckListParametersByRequestId : function(requestId){
				return TasksResources.checkListParametersByRequestId.get({requestId : requestId}).$promise;
			}, 
			getCheckListParametersByDealId : function(dealId){
				return TasksResources.checkListParametersByDealId.get({dealId : dealId}).$promise;
			},
			postComplianceCheckList : function(dealId,complianceCheckList){
				if(complianceCheckList.complianceIssuesDate && complianceCheckList.complianceIssuesDate.getTime)
					complianceCheckList.complianceIssuesDate = complianceCheckList.complianceIssuesDate.getTime() ;  
				if(complianceCheckList.clearanceDate && complianceCheckList.clearanceDate.getTime)
					complianceCheckList.clearanceDate = complianceCheckList.clearanceDate.getTime();
				return TasksResources.dealProcessComplianceCheckList.save({id : dealId}, complianceCheckList).$promise ; 
			},
			postSigingCheckList : function(dealId,sigingCheckList){
				return TasksResources.dealProcessSigningChecklist.save({id : dealId},sigingCheckList).$promise ;
			},
			postDisbursementChecklist: function(dealId,disbursementChecklist){
				if(disbursementChecklist.dropDeadDate && disbursementChecklist.dropDeadDate.getTime)
					disbursementChecklist.dropDeadDate = disbursementChecklist.dropDeadDate.getTime() ;
				return TasksResources.dealProcessDisbursementChecklist.save({id : dealId},disbursementChecklist).$promise ;
			},
			postExitCheckList : function(dealId,exitCheckList){
				return TasksResources.dealProcessExitCheckList.save({id : dealId},exitCheckList).$promise ;
			},
			getEventsBetweenDates : function(startDate,endDate){
				return TasksResources.calendar.query({startDate : startDate , endDate : endDate}).$promise;
			},
	}
	return DealProcess;
}])