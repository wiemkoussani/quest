app.controller('documentListController',function($scope,$uibModal,$timeout,Company ,NotificationMsg){

	/***	Initialization	****/
	var companyFactory = new Company();
	$scope.dealId = $scope.getId();
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.refresh = function(){
		$scope.loaderPage = true ; 
		companyFactory.getDealCompanyDocuments($scope.dealId).then(function(data){
			$scope.DataDocumentList = data;
			$scope.loaderPage = false ; 
		});
	};
	$scope.refresh() ; 
	
	/**** Co-investors ****/
	$scope.columnDefsDocumentList = [
	                     {
	                    	 field: 'name',
	                    	 headerCellLabel : 'Document',
	                    	 type: 'string',
	                    	 minWidth:'130'
	                     },
	                     {
	                    	 field: 'description',
	                    	 headerCellLabel : 'Description',
	                    	 type : 'string',
	                    	 minWidth:'120'
	                     },
	                     {
	                    	  field: 'attachment',
	                    	  headerCellLabel : 'Attachement',
	                    	  type : 'button',
	                    	  cellTemplate : '<div class="ui-grid-cell-contents" style="margin: 0 auto;padding-bottom: 0;padding-top: 2px;">'+
	                    	  				'<a class="btn btn-default btn-action" title="Edit" ng-href="/africinvest-erp/rest/erp/files/download/{{row.entity.id}}"><i class="fa fa-download" aria-hidden="true"></i></a>'+
	                    	  				'</div>',
	                    	  minWidth:'155'
	                     }
	                     ];
	
	$scope.DataDocumentList = [];
	$scope.dealId = $scope.getId();
	$scope.documentGridOptions = {
			add: function () {
				$scope.add();
			},
			remove : function(row){
				var message="Do you really want to delete this document?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller : 'alertDealListController',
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
    				companyFactory.removeDocument($scope.dealId,row.id).then(function(data){
    					$scope.refresh() ;
    				})
    			})
			},
			scrollable:true,
			title: "documents", 
			content: "document"
	}
	$scope.add = function(){
		if($scope.dealId){
			var modalInstance = $uibModal.open({
				templateUrl: 'addDocuments.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addDocumentsController',
				resolve : {
					id : function(){
						return $scope.dealId;
					},
				},
			});
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.refresh() ;
					NotificationMsg.successMsg('Success','Your changes are saved with success');
				}
			})
		}
	}
});