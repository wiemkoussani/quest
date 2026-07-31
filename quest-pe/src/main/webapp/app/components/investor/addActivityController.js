app.controller('addActivityController',function($scope,ROOT,$uibModal,$uibModalInstance,$timeout,activityToEdit,investorId,uibDateParser,uiUploader,Investor,AfricinvestEntity,$stateParams){
	
	/** Initialization **/
	$scope.activity = {introducedDate : ((new Date()).setHours(0,0,0,0)),type : undefined,externalParticipants : [], internalParticipants : [], relatedTo: undefined, subject: undefined, notes : undefined ,introducer:undefined, documents:[]};
	var africinvestEntityFactory = new AfricinvestEntity() ;
	var investorFactory = new Investor() ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	if(activityToEdit){
		$scope.title = "Edit activity";
		$scope.activity = angular.copy(activityToEdit);
	}
	else{
		$scope.title = "Add activity";
		$scope.activity.introducedDate = (new Date()).setHours(0,0,0,0);
		$scope.activity.relatedTo = [];
		investorFactory.getInvestor(investorId).then(function(data){
			data.name = data.institutionName;
			$scope.activity.relatedTo.push(data);
		})
	}
	
	investorFactory.getActivityTypes().then(function(data){
		$scope.types = data ;
	}) 
	
	/***	to initialize related to by the investor	***/
	if($stateParams.profileId){
		africinvestEntityFactory.getAfricinvestEntity($stateParams.profileId).then(function(data){
			$scope.relatedToList.push(data) ;
			if(!activityToEdit){
				$scope.activity.relatedTo.push(data) ;
			}
		}) 
		
	}
	
	
	/***	refresh Related To 	***/
	$scope.relatedToList = []
	$scope.refreshRelatedTo = function(word){
		$scope.relatedToList = [];
		if(word){
			$scope.showRelatedToLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds(word).then(function(data){
				$scope.relatedToList = data ;
				$timeout(function(){
					$scope.showRelatedToLoader = false;
				},1700);
			})
		}
	}
	
	$scope.refreshExternalParticipants = function(word){
		$scope.externalParticipantsList = [];
		if(word){
			$scope.externalParticipantLoader = true ;
			africinvestEntityFactory.getContacts(word).then(function(data){
				$scope.externalParticipantsList = data ;
				$timeout(function(){					
					$scope.externalParticipantLoader = false ;
				},1500);
			})
		}
	}
	$scope.refreshInternalParticipants = function(word){
		$scope.internalParticipantsList = [];
		if(word){
			$scope.internalParticipantLoader = true ;
			africinvestEntityFactory.getUsers(word).then(function(data){
				$scope.internalParticipantsList = data ;
				$timeout(function(){					
					$scope.internalParticipantLoader = false ;
				},1500);
			})
		}
	}
	
	$scope.createdByList = [];
	$scope.refreshCreatedBy = function(word){
		if(word){
			$scope.showSpinner = true ;
			africinvestEntityFactory.getFoundUsers(word).then(function(data){
				$scope.createdByList = [];
				$scope.createdByList = data ;
				$timeout(function(){					
					$scope.showSpinner = false ;
				},700);
			})
		}
	}
	
	
	/**	transform tag to related to object**/
	  $scope.transformTagTorelatedToObject = function (newTag) {
		  if(newTag.startsWith("#")){
			  var item = { id:null, name: newTag};
			  return item;
		  }
		  return null;
	  };
	

	
	/***	Cancel	***/
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	/***	to be draggable	***/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	/***	Save 	***/
	$scope.save = function(){
		investorFactory.saveInvestorActivity($scope.activity).then(function(data){
			$uibModalInstance.close(data);
		})
	}
	/*******************************************/
	
	$timeout(function(){
		angular.element("#related-to .ui-select-match-item:first").css({'pointer-events':'none'});
		angular.element("#related-to .ui-select-match-item:first .ui-select-match-close").css({'display':'none'});		
		$scope.onRemove();
		angular.element("#related-to").click(function(){
			$scope.disabledRelated = false ;
			
		});
	});
	
	$scope.onRemove = function(){
		if ($scope.activity.relatedTo.length === 1)
			$scope.disabledRelated = true ;
	}
	
	$scope.testFn = function(keyCode) {
		if(keyCode == 37 || keyCode == 39 ){
			$scope.disabledRelated = true ;
			angular.element("#related-to .ui-select-match-item:not(:first) .ui-select-match-close").css('cssText' ,"display: block !important;");
			$timeout(function(){
				
				angular.element("#related-to").trigger('click');				
			},100)
			
		}else if (keyCode == 8 && $scope.activity.relatedTo.length !== 1){
			$scope.disabledRelated = false ;
		}
	}

	
	
   /***	Up loading files 	****/
    
    $scope.filesToUpload = [];
    
    $scope.uploadFiles = function() {
        uiUploader.startUpload({
            url: ROOT+'/rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.activity.documents)
                	$scope.activity.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.activity.documents.push(JSON.parse(response));
                $scope.filesToUpload = [];
                uiUploader.files=[];
                uiUploader.removeFile(file);
                $scope.$apply();
                
            }
        });
    };
    
    
    /*** to select files tp upload	****/
    $timeout(function(){    	
    	var element = document.getElementById('file');
    	element.addEventListener('change', function(e) {
    		var files = e.target.files;
    		uiUploader.addFiles(files);
    		$scope.filesToUpload = uiUploader.getFiles();
    		$scope.$apply();
    	});
    });
    
    /***	delete document***/
    $scope.deleteDocument=function(documentId){
    	var filtredArray = $scope.activity.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.activity.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };

    /***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	        resolve : {
	        	investor : function(){
	        		return null;
		        }
	        }
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.activityParam.externalParticipantsList.push(result);
				$scope.activity.externalParticipants.push(result);
			}
		})
	}
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.activity[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.activity[field] = result;
		})
	}
	
})