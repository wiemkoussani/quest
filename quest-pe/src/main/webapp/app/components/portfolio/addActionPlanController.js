app.controller('addActionPlanController', function($scope,$timeout,$uibModalInstance,$uibModal,Company,Portfolio, dealId,actionPlanToEdit,AfricinvestEntity,NotificationMsg){
	/***	initialization 	***/
	$scope.actionPlan = { };
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	var africinvestEntityFactory = new AfricinvestEntity() ; 
var history = [];
	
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
	
	var portfolioFactory = new Portfolio() ;
	var companyFactory = new Company() ;
	companyFactory.getESGActionPlanParameters().then(function(data){
		$scope.actionPlanParameters = data ; 
		if(actionPlanToEdit){
			$scope.reponsibleListParameters.push(actionPlanToEdit.responsible)
			
			
			$scope.actionPlan=actionPlanToEdit ;
			$scope.updateValue($scope.actionPlan.progress);
		}
	})
	
	/****	refresh reposnible List****/
	$scope.reponsibleListParameters = [] ; 
	$scope.refreshReponsibleList = function(word){
		$scope.reponsibleListParameters = [];
		if(word){
			$scope.showResponsibleSpinner = true ;
			africinvestEntityFactory.getFoundCompaniesOtherCompaniesContacts(word).then(function(data){
				$scope.reponsibleListParameters = data ;
				$timeout(function(){					
					$scope.showResponsibleSpinner = false ;
				},700);
			})
		}
	}
	
	/****	refresh reposnible List****/
	$scope.companyListParameters = [] ; 
	$scope.refreshCompanyList = function(word){
		$scope.companyListParameters = [];
		if(word){
			$scope.showCompanySpinner = true ;
			africinvestEntityFactory.getFoundInPortfolioCompanies(word).then(function(data){
				$scope.companyListParameters = data ;
				$timeout(function(){					
					$scope.showCompanySpinner = false ;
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
		 portfolioFactory.saveActionPlan($scope.actionPlan).then(function(data){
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
					NotificationMsg.successMsg('Success','Action plan history was successfully saved');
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
	    
})