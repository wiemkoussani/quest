app.controller('conflictedContactsController',function($scope,$uibModal,$timeout,NotificationMsg,uiUploader,ROOT,OutlookConflictedContacts,Contact){
	/***	initialization	***/
	var currentPage =1 ;
	var conflictedContactFactory = new OutlookConflictedContacts();
	var contactFactory = new Contact();
	$scope.itemsPerPage = 20;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.columnDefs = [
		{
			field: 'firstName',
		    headerCellLabel : 'First Name',
		    type : 'string',
		    minWidth:'140',
		},
		{
			field: 'lastName',
		    headerCellLabel : 'Last Name',
		    type : 'string',
		    minWidth:'140'
		},
		{
			field: 'employee.name',
			displayName:'Company',
		    headerCellLabel : 'Company',
		    type: 'string',
		    minWidth:'140'
		},
		{
			field: 'type',
		    headerCellLabel : 'Type',
		    type : 'string',
		    minWidth:'120',
		    cellTemplate : '<span class="cell-height info-item">'+
			   '{{grid.appScope.displayType(row.entity[col.field])}}'+
			   '</span>',
		        columnFunctions :	{
		        	displayType : $scope.displayType
		        }
		},
		{
			field: 'jobTitle',
		    headerCellLabel : 'Job title',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'email',
		    headerCellLabel : 'Email',
		    type : 'string',
		    minWidth:'140'
		},
		{
			field: 'phone',
		    headerCellLabel : 'Phone',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'strategy',
		    headerCellLabel : 'Strategy',
		    cellTemplate: '<select class="form-control" style="width: 77% !important;height: 27px !important;font-size: 10px !important;margin-top: 5px;" ng-model="row.entity.strategy">'+
		    ' <option value="Discard">Discard</option>'+
		    ' <option value="Keep First">Keep First</option>'+
		    ' <option value="Merge">Merge</option>'+
		    ' <option value="Keep Both">Keep Both</option>'+
		    '</select>',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'resolve',
		    headerCellLabel : 'Resolve',
		    cellTemplate: '<input type="button" style="width: 57% !important;height: 57% !important;margin-left: 20px;margin-top: 7px;" ng-click="grid.appScope.resolve(row)" class="btn btn-default btn-form btn-save" value="Resolve" ng-disabled="!row.entity.strategy">'+
		    '</select>',
		    type : 'string',
		    minWidth:'120',
			columnFunctions : { 
				resolve :function (row){
				contactFactory.getContact(row.entity.identicalContactId).then(function(data){
	    			$scope.identicalContact = data;
		    	if(row.entity.strategy === "Merge"){
		    		var modalInstance = $uibModal.open({
					templateUrl: 'mergeConflictedContacts.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
			        size: 'lg',
		    		controller : 'mergeConflictedContactsController',
		    		resolve :{
		    			contact:function(){
		    				return row.entity;
		    			},
		    			identicalContact:function(){
		    				return $scope.identicalContact;
		    			},
		    		}
			    	});
			    	modalInstance.result.then(function(result){
	    			conflictedContactFactory.merge(row.entity.identicalContactId,row.entity.id,result).then(function(data){
	    				refresh(1,$scope.itemsPerPage);
	    			})
			    	})
	    		}else{
	    			var message="Do you really want to do this operation ?";
	    			var popupType = popupTypesEnum.CONFIRMATION;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alert.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertOutlookController',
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
	    				if(row.entity.strategy === "Keep First"){
	    					conflictedContactFactory.KeepFirst(row.entity.id).then(function(data){
	    						refresh(1,$scope.itemsPerPage);
	    					})
	    				}else if(row.entity.strategy === "Discard"){
	    					conflictedContactFactory.discardFirst(row.entity.identicalContactId,row.entity.id).then(function(data){
	    						refresh(1,$scope.itemsPerPage);
	    					})
	    				}else if(row.entity.strategy === "Keep Both"){
	    					conflictedContactFactory.keepBoth(row.entity.identicalContactId,row.entity.id).then(function(data){
	    						refresh(1,$scope.itemsPerPage);
	    					})
	    				}
	    			});
	    		}
				})
				}
			}
		},
		];

		$scope.showGrid=false ;
		var refresh = function(page,itemsPerPage) {
			$scope.loaderPage = true;
			conflictedContactFactory.getConflictedContacts(page,itemsPerPage).then(function(data){
					$scope.data = data.results ;
					$scope.paginationOptions={
							totalItems: data.count,
							getPage:function(newPage,pageSize){
								refresh(newPage,$scope.paginationOptions.itemsPerPage);
							},
							itemsPerPage : itemsPerPage
					}
					$scope.loaderPage = false;
					$scope.showGrid=true ;
				})
		}
		refresh(1,$scope.itemsPerPage);
	
	$scope.options = { 
     		add : function(){
     		},
     		scrollable:true,
     		title :"outlook",
     		content : "outlook",
     };
})