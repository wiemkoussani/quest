app.factory('TasksResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/****	DealProcess		****/
//		dealProcessComplianceCheckList : $resource(ROOT+'rest/erp/process/:id/complianceCheckList'),
//		dealProcessSigningChecklist: $resource(ROOT+'rest/erp/process/:id/sigingCheckList'),
//		dealProcessDisbursementChecklist: $resource(ROOT+'rest/erp/process/:id/disbursementChecklist'),
//		dealProcessExitCheckList : $resource(ROOT+'rest/erp/process/:id/exitCheckList'),
		
		complianceCheckList : $resource(ROOT+'rest/erp/process/complianceCheckList/:checkListId'),
		sigingCheckList : $resource(ROOT+'rest/erp/process/sigingCheckList/:checkListId'),
		disbursementChecklist : $resource(ROOT+'rest/erp/process/disbursementCheckList/:checkListId'),
		exitCheckList : $resource(ROOT+'rest/erp/process/exitCheckList/:checkListId'),
		checkListParametersByRequestId : $resource(ROOT+'rest/erp/process/:requestId/checkListParametersByRequestId'),
		checkListParametersByDealId : $resource(ROOT+'rest/erp/process/:dealId/checkListParameters'),
		dealProcessComplianceCheckList : $resource(ROOT+'rest/erp/process/:id/complianceCheckList'),
		dealProcessSigningChecklist: $resource(ROOT+'rest/erp/process/:id/sigingCheckList'),
		dealProcessDisbursementChecklist: $resource(ROOT+'rest/erp/process/:id/disbursementCheckList'),
		dealProcessExitCheckList : $resource(ROOT+'rest/erp/process/:id/exitCheckList'),
		
		getMoreInformationRequests : $resource(ROOT+'rest/erp/process/moreInformationsRequests'),
		answerToMoreInformationRequest : $resource(ROOT+'rest/erp/process/:reqId/answerToRequest'),
		validationRequests : $resource(ROOT+'rest/erp/process/validationRequests'),
		validateRequest : $resource(ROOT+'rest/erp/process/validateRequest/:reqId'),
		rejectRequest: $resource(ROOT+'rest/erp/process/rejectRequest/:reqId'),
		
		moreInformationRequest : $resource(ROOT+'rest/erp/process/:validationId/moreInformationRequest', {mirId:'@mirId'}),
		calendar : $resource(ROOT+'rest/erp/calendar/calendar',{startDate:"@startDate"},{endDate:"@endDate"}),
	}
}])