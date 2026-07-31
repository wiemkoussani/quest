app.controller('addActionPlanController', function(ROOT,$scope,$timeout,uiUploader,$uibModalInstance,$uibModal,Company, dealId,actionPlanToEdit,AfricinvestEntity,NotificationMsg){
	
	/***	initialization 	***/
	$scope.actionPlan = { };
	var africinvestEntityFactory = new AfricinvestEntity() ; 
	var history = [];
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	if(!actionPlanToEdit){
		$scope.title = "Add action plan" ;
	}
	else{
		$scope.title = "Edit action plan" ;	
		history = actionPlanToEdit.history;
	}
	
	/********************** Input range **********************/
	$scope.minProgress= 0 ;
	$scope.maxProgress = 100 ;
	$scope.updateValue = function (val) {	
		$scope.progressInput = angular.element('input[type=range]');
		$scope.progressInput.css({
			'backgroundSize':val+ '% 100%'
		});
	}
	/*********************************************************/
	
	var companyFactory = new Company() ;
	companyFactory.getESGActionPlanParameters().then(function(data){
		$scope.actionPlanParameters = data ; 
		if(actionPlanToEdit){
			$scope.reposnibleListParameters.push(actionPlanToEdit.responsible)
			
			
			$scope.actionPlan=actionPlanToEdit ;
			$scope.updateValue($scope.actionPlan.progress);
		}
	})
	
	/****	refresh reposnible List****/
	$scope.reposnibleListParameters = [] ; 
	$scope.refreshReposnibleList = function(word){
		$scope.reposnibleListParameters = [];
		if(word){
			$scope.showResponsibleSpinner = true;
			africinvestEntityFactory.getFoundCompaniesOtherCompaniesContacts(word).then(function(data){
				$scope.reposnibleListParameters = data ;
				$timeout(function(){					
					$scope.showResponsibleSpinner = false; 
				},700);
			})
		}
	}
	
	
	/**Close Modal**/
	 $scope.cancel = function(){
		 $uibModalInstance.dismiss() ; 
	 };
	 
	
	 
	 /**	to enable modal draggable	**/
	 setTimeout(function () {
		 $scope.draggableModal = {handle: ".modal-header", scroll:false }
		 $('.modal-dialog').draggable($scope.draggableModal);
	 },500);
	    
	 /***	save	***/
	 $scope.save = function(){
		 companyFactory.saveESGActionPlan(dealId, $scope.actionPlan).then(function(data){
			 $uibModalInstance.close(data) ;
		 })
	 }  
	 
	 /***	save	***/
	 $scope.showHistory = function(){
		 var modalInstance = $uibModal.open({
				templateUrl: 'actionPlanHistory.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'actionPlanHistoryController',
		        resolve : {
			        history : function(){
			        	return history;
			        }
		        },
			});
			modalInstance.result.then(function(result){
				if(result){
					$scope.actionPlan.history = result;
					NotificationMsg.successMsg('Success','The company was successfully saved');
				}
			})
	 } 
	 
	 /***	add Summarized Contact	***/
		$scope.addSummarizedContact = function(){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addSummarizedContact.html',
		        backdrop : false,
		        windowClass: 'modal-1 sub-modal',
		        controller : 'addSummarizedContactController',
		        resolve : {
		        	company : function(){
		        		return null;
			        }
		        }
		      });
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.contact={
							name : result.firstName+' '+result.lastName,
							id : result.id,
							type : 'CONTACT'
					};
					$scope.actionPlan.responsible = $scope.contact;
				}
			})
		}
		
		
		$scope.getTextEditor = function(field){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.actionPlan[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.actionPlan[field] = result;
			})
		}
		
		 /***	Up loading files 	****/
		$scope.filesToUpload = [];
	    $scope.uploadFiles = function() {
	        uiUploader.startUpload({
	        	url: ROOT+'rest/erp/files/upload',
	            concurrency: 2,
	            onProgress: function(file) {
	                $scope.$apply();
	            },
	            onCompleted: function(file, response) {
	                if(!$scope.actionPlan.documents)
	                	$scope.actionPlan.documents=[];
	                file.documentDto = JSON.parse(response);
	                $scope.actionPlan.documents.push(JSON.parse(response));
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
	    	var filtredArray = $scope.actionPlan.documents.filter(function(item){
	    		if (item.id != documentId)
	    		 return  item;
	    	});
	    	 $scope.actionPlan.documents = filtredArray;
	    }
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
	    
})