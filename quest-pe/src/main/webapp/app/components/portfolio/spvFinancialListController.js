app.controller("spvFinancialListController",function ($scope,Company, $uibModal, $timeout, $location,SPV,$filter,NotificationMsg,RedirectionFactory,uiGridConstants) {
	
	var spvFactory = new SPV();
	var companyFactory = new Company();
	$scope.spvId = $scope.getId();
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.columnDefs = [
		{
			field: 'currency.name',
			displayName:'Currency',
			headerCellLabel : 'Currency',
			type : 'string',
			minWidth:'110'
		},
		{
			field: 'date',
		    headerCellLabel : 'date',
		    minWidth:'100',
		    type: 'date',
			cellFilter: 'date:\'dd/MM/yyyy\'',
			minWidth:'120'
		}
		];
	
	
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectToEditSpvFinancialPage($scope.spvId,entity.id);
			},
			add : function () {
				$scope.add(); 
			},
			remove : function(entity){
				 var message="Do you really want to delete this Financial ?";
				 var popupType = popupTypesEnum.CONFIRMATION;
				 var modalInstance = $uibModal.open({
					 templateUrl: 'alertPortfolioList.html',
					 backdrop : false,
					 windowClass: 'modal-1',
					 controller :  'alertPortfolioListController',
					 resolve :{
						 message:function(){
							 		return message;
				 				},
				 		popupType: function(){
				 					return popupType;
				 					},
				 				}
				 });
				 modalInstance.result.then(function(){
					 	spvFactory.removeFinancial(entity.id).then(function(result){
					 		spvFactory.getFinancialsList($scope.spvId).then(function(data){
					 			$scope.data=data;
					 		})
					 		})
					 	})
					},
			scrollable:true,
			title : "financials",
			content : "financial" ,
		 	
	};
	
	$scope.data = [];
	$scope.dealId=455;
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	spvFactory.getFinancialsList($scope.spvId).then(function(data){
		$scope.data=data;
		$scope.showGrid=true ;
		$scope.loaderPage = false ;
						
	});

	/** Add Financial Modal **/
	$scope.add = function(){
		RedirectionFactory.redirectToAddSpvFinancialPage($scope.spvId);
	}
		
});