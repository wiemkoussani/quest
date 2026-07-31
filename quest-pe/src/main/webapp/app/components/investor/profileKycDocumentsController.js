app.controller("profileKycDocumentsController",function($scope,$uibModal,Investor,$timeout,NotificationMsg){
	/***	Initialization	****/
	
	var investorFactory = new Investor() ;
	$scope.refresh = function(){
		investorFactory.getInvestor($scope.investorId).then(function(data){
			$scope.DataDocumentList = data.documents;
		})
		
	}
	$scope.refresh() ; 
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	/**** Co-investors ****/
	$scope.columnDefsDocumentList = [
	                     {
	                    	 field: 'name',
	                    	 headerCellLabel : 'Document',
	                    	 type: 'string',
	                    	 minWidth:'120'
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
	                    	  cellTemplate : '<div class="ui-grid-cell-contents" ng-show="row.entity.id" style="margin: 0 auto;padding-bottom: 0;padding-top: 2px;">'+
	                    	  				'<a class="btn btn-default btn-action" title="Edit" ng-href="/africinvest-erp/rest/erp/files/download/{{row.entity.id}}"><i class="fa fa-download" aria-hidden="true"></i></a>'+
	                    	  				'</div>',
	                    	  minWidth:'140'
	                     }
	                     ];
	
	$scope.DataDocumentList = [];
	$scope.documentGridOptions = {
			add: function () {
				$scope.add();
			},
			remove : function(row){
					var message="Do you really want to delete this document?";
					var popupType = popupTypesEnum.CONFIRMATION;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertInvestorList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertInvestorListController',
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
	    				investorFactory.removeKycDocument($scope.investorId,row.id).then(function(data){
	    					$scope.refresh() ;
	    				})
	    			})
    		},
			scrollable:true,
			title: "documents", 
			content: "document"
	}
	$scope.add = function(){
			var modalInstance = $uibModal.open({
				templateUrl: 'addDocuments.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addDocumentsController',
				resolve : {
					investorId : function(){
			        	return $scope.investorId;
			        }
				},
			});
			
			modalInstance.result.then(function(result){
					$scope.refresh() ;
					NotificationMsg.successMsg('Success','Document saved with success');
			})
	}
});