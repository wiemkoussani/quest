app.controller('changeDealStatusController',function($scope,$uibModalInstance,$uibModal,messageToShow,popupType,newStatus,showReasonOfRejection){
	
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	
	$scope.requiredFields={
	    'SCREENING_COMMITTEE':['Sector (GICS)', 'E&S category', 'Company currency', 'Date', 'Turnover', 'Equity', 'EBITDA', 'Net Income', 'Total Assets', 'Deal quality', 'Deal currency', 'Operation Type', 'Sourcing Context', 'Deal size (in K\'Fcy)'],	
		'TERM_SHEET':['Sought Transaction', 'Use of funds'],
		'DUE_DILIGENCE':['Probability of closing'],
		'SIGNING':['IC approval','Date','Description', 'Equity (in KLcy)', 'Quasi-equity (in KLcy)','Equity (in KFcy)', 'Quasi-equity (in KFcy)'],
		'IN_PORTFOLIO':['Countries of operations', 'Adress', 'Incorporation date', 'Date of start activity', 'Website', 'Legal form', 'Auditors']
	}
	
	$scope.messageToShow = messageToShow ;
	$scope.popupType = popupType;
	$scope.newStatus = newStatus;
	$scope.showReasonOfRejection = showReasonOfRejection;
	$scope.reasonOfRejection;
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);

	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/**	deal status	***/
	$scope.changeStatus = function(){
		$uibModalInstance.close({'reasonOfRejection': $scope.reasonOfRejection});
	} 
	
	$scope.getTextEditor = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.reasonOfRejection);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.reasonOfRejection = result;
		})
	} 
})