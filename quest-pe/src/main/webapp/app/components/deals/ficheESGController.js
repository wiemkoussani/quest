app.controller('ficheESGController',function(ROOT,$scope,$uibModal,uiUploader,$timeout,$window,$document,Company,NotificationMsg,$location, AfricinvestEntity,uiGridConstants){
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	var africinvestEntityFactory = new AfricinvestEntity() ;
	var visitHistoryListToDisable=[];
	var enhancementsListToDisable=[];
	var riskRatingsListToDisable=[];
	var certificationsListToDisable=[];
	var incidentsListToDisable=[];
	/** Edit link dropbox **/
	$scope.showEditLnk = true;
	$scope.editLink = function (){
		$scope.showEditLnk = !$scope.showEditLnk ;
	}
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 79 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 79 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	$scope.contacts = [] ;
	$scope.refreshNameList = function(word){
		$scope.contacts = [];
		if(word){
			$scope.showNameSpinner = true ;
			africinvestEntityFactory.getContacts(word).then(function(data){
				$scope.contacts = data ;
				$timeout(function(){					
					$scope.showNameSpinner = false;
				},700);
			})
		}
	}

	 /***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(){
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
				$scope.ficheESG.contacts.push(result);
			}
		})
	}
	
	/************Initializations***************/	
	var  ficheESGFactory = new Company();
	
	$scope.ficheESG = {aps : {},asdg : {}, enhancements : [], visitHistory : [], riskRatings : [], certifications : [], incidents : []};
	$scope.ficheESGParam ={};
	
	
	$scope.loaderPage = true ; 
	ficheESGFactory.getFicheESGParam($scope.dealId).then(function(data){
		$scope.ficheESGParam = data;
		if($scope.dealId){
			ficheESGFactory.getFicheESG($scope.dealId).then(function(data){
				$scope.ficheESG = data;
				$scope.loaderPage = false ; 
			})
		}
	})
	
	/**********************************************************************************************************************/
	/***********************************************		ADD MODALS 	***************************************************/	
	/**********************************************************************************************************************/
	
	/*****	add	enhancement 	*****/
	$scope.addEnhancement = function(enhancement,index){
		var modalInstance = $uibModal.open({
			templateUrl: 'addEnhancement.html',
	        backdrop : false,
	        resolve : {
	        	enhancementToEdit : function(){
		        	return angular.copy(enhancement);
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addEnhancementController',
	      });
		
		modalInstance.result.then(function(resultEnhancement){
			if(typeof index === 'undefined')
			{
				$scope.ficheESG.enhancements.push(resultEnhancement);
			}
			else{
				$scope.ficheESG.enhancements[index] = resultEnhancement;
			}
		})	
	}
	
	/*****	add	visit 	*****/
	$scope.addVisit = function(visit,index){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addVisit.html',
	        backdrop : false,
	        resolve : {
	        	visitToEdit : function(){
		        	return angular.copy(visit);
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addVisitController',
	      });
		
		modalInstance.result.then(function(resultVisit){
			if(typeof index === 'undefined')
			{
				$scope.ficheESG.visitHistory.push(resultVisit);
			}
			else{
				$scope.ficheESG.visitHistory[index] = resultVisit;
			}
		})	
	}
	
	/*****	add risk rating 	*****/
	$scope.addRiskRating = function(riskRating,index){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addRiskRating.html',
	        backdrop : false,
	        resolve : {
	        	riskRatingToEdit : function(){
		        	return angular.copy(riskRating);
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addRiskRatingController',
	      });
		
		modalInstance.result.then(function(resultRiskRating){
			if(typeof index === 'undefined')
			{
				$scope.ficheESG.riskRatings.push(resultRiskRating);
			}
			else{
				$scope.ficheESG.riskRatings[index] = resultRiskRating;
			}
		})	
	}
	
	/*****	add cerification	*****/
	$scope.addCertification = function(certification,index){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addCertification.html',
	        backdrop : false,
	        resolve : {
	        	certificationToEdit : function(){
		        	return angular.copy(certification);
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addCertificationController',
	    });
		
		modalInstance.result.then(function(resultCertification){
			if(typeof index === 'undefined')
			{
				$scope.ficheESG.certifications.push(resultCertification);
			}
			else{
				$scope.ficheESG.certifications[index] = resultCertification;
			}
		});	
	}

	/****	add incident	*****/
	$scope.addIncident = function(incident,index){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addIncident.html',
	        backdrop : false,
	        resolve : {
	        	incidentToEdit : function(){
		        	return angular.copy(incident);
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addIncidentController',
	      });
		
		modalInstance.result.then(function(resultIncident){
			if(typeof index === 'undefined')
			{
				$scope.ficheESG.incidents.push(resultIncident);
			}
			else{
				$scope.ficheESG.incidents[index] = resultIncident;
			}
		})	
	}
	
	/***********object inside accordions*******/
	
	$scope.enhancementsControl = {addFunction : $scope.addEnhancement};
	$scope.visitHistoryControl = {addFunction : $scope.addVisit};
	$scope.riskRatingsControl = {addFunction : $scope.addRiskRating};
	$scope.certificationsControl = {addFunction : $scope.addCertification};
	$scope.incidentsControl = {addFunction : $scope.addIncident}
	
	
	/********************************************************************************************************************************************/
	/**********************************************************		 grid defs 		************************************************************/
	/********************************************************************************************************************************************/
	
	
	/******ESG Visits History****/
	$scope.visitHistoryColumnDefs=[
	{
		field : 'date',
		type: 'date',
		cellFilter: 'date:\'dd/MM/yyyy\'',
		minWidth:'80',
		headerCellLabel :'Date',
		defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	},
	{
		field : 'visitQues',
		type: 'string',
		headerCellLabel :'Visit/Questionnaire',
		minWidth:'150'
	},
	{
		field: 'madeBy',
	    isMultiple: true,
	    type: 'object',
	    cellClass:'multiple-col',
	    minWidth:'120',
	    headerCellLabel : 'Visit Mabe By',
	    cellTemplate : '<div class="content-participant">'+
	    			   '<span class="{{col.field}} row-col">'+
	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	    			   '{{grid.appScope.madeBy(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	    			   '</span>'+
	                   '</span></div>' +
	                   '<div class="content-popover">'+
	                   '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
		               '<script type="text/ng-template" id="internalTpl.html">'+
		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
		               '</script>'+
		               '</div>',
	   columnFunctions :	{
		   madeBy : function(entity){
			   return entity.name;
		   }
	   }		  
	},
	{
		field : 'dueDilMon',
		headerCellLabel :'Due Dil.Monit',
		type: 'string',
		cellTemplate : '<span class="cell-height left-item">'+
			           '{{grid.appScope.DueDilMon(row.entity[col.field])}}'+
                       '</span>',
        columnFunctions :	{
        	DueDilMon : function(item){
        		if(item == "Due_Diligence")
        			item = "Due Diligence";
        		return item;
        	}
        },
        minWidth:'130'
	},
	];
	
	$scope.visitHistoryOptions= {
			edit : function(entity){
				for(var i = 0 ; i < $scope.ficheESG.visitHistory.length; i++){
					if ($scope.ficheESG.visitHistory[i].id == entity.id){
						index = i;
						break
					}
				}
				$scope.addVisit(entity,index);
			},
			add : function () {
				$scope.addVisit();
			},
			remove : function(row){
				var message="Do you really want to delete this ESG visits history ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				for(var i=0; i<$scope.ficheESG.visitHistory.length;i++){
	    				if($scope.ficheESG.visitHistory[i].id==row.id){
	    					$scope.ficheESG.visitHistory[i].disabled= true;
	    					visitHistoryListToDisable.push($scope.ficheESG.visitHistory[i]);
	    					$scope.ficheESG.visitHistory.splice(i,1);
	    					break;
	    				}
	    			}
    			})
				
			},
			scrollable:true,
			title : "visits history",
			content : "visit",
			withFixedHeaderSmall: true
	}
	
	
	/******	ENHANCEMENTS/IMPROVEMENTS 	****/
	$scope.enhancementsColumnDefs = [
	{
		field : 'type.value',
		displayName:'Enhancement ',
		headerCellLabel :'Enhancement ',
		minWidth:'120'
	},
	{
		field : 'year',
		type: 'number',
		headerCellLabel :'Year',
		minWidth:'80',
		defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	},
	{
		field : 'description',
		headerCellLabel :'Description ',
		minWidth:'180',
		cellFilter: 'htmlToPlaintext',
	},
	];
	
	$scope.enhancementsOptions= {
			edit : function(entity){
				for(var i = 0 ; i < $scope.ficheESG.enhancements.length; i++){
					if ($scope.ficheESG.enhancements[i].id == entity.id){
						index = i;
						break
					}
				}
				$scope.addEnhancement(entity,index);
			},
			add : function () {
				$scope.addEnhancement();
			},
			remove : function(row){
				var message="Do you really want to delete this Enhancement/Emprovement ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				for(var i=0; i<$scope.ficheESG.enhancements.length;i++){
	    				if($scope.ficheESG.enhancements[i].id==row.id){
	    					$scope.ficheESG.enhancements[i].disabled= true;
	    					enhancementsListToDisable.push($scope.ficheESG.enhancements[i]);
	    					$scope.ficheESG.enhancements.splice(i,1);
	    					break;
	    				}
	    			}
    			})
				
			},
			scrollable:true,
			title: "enhancement/improvements",
			content: "enhancement",
			withFixedHeaderSmall: true
	}
	
	
	/********		Risk Rating		***********/
	$scope.riskRatingsColumnDefs= [
	{
		field : 'name',
		headerCellLabel :'Name',
		minWidth:'110'
	},
	{
		field : 'entryLevel.value',
		displayName:'Level at entry',
		headerCellLabel :'Level at entry',
		minWidth:'140'
	},
	{
		field : 'currExitLevel.value',
		displayName:'Current/exit level',
		headerCellLabel :'Current/exit level',
		minWidth:'160'
	}
	];
	
	$scope.riskRatingsOptions= {
			edit : function(entity){
				for(var i = 0 ; i < $scope.ficheESG.riskRatings.length; i++){
					if ($scope.ficheESG.riskRatings[i].id == entity.id){
						index = i;
						break
					}
				}
				$scope.addRiskRating(entity,index);
			},
			add : function () {
				$scope.addRiskRating();
			},
			remove : function(row){
				var message="Do you really want to delete this Risk Rating ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				for(var i=0; i<$scope.ficheESG.riskRatings.length;i++){
	    				if($scope.ficheESG.riskRatings[i].id==row.id){
	    					$scope.ficheESG.riskRatings[i].disabled= true;
	    					riskRatingsListToDisable.push($scope.ficheESG.riskRatings[i]);
	    					$scope.ficheESG.riskRatings.splice(i,1);
	    					break;
	    				}
	    			}
    			})
				
			},
			scrollable:true,
			title:"risk rating",
			content :"risk",
			withFixedHeaderSmall: true
	}
	
	$scope.certificationsColumnDefs=[
	{
		field : 'name',
		headerCellLabel :'Name',
		minWidth:'110'
	},
	{
		field : 'year',
		headerCellLabel :'Year',
		minWidth:'110',
		defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	},
	{
		field : 'futureYear',
		headerCellLabel :'Future Year',
		minWidth:'110'
	}
	];
	
	$scope.certificationsOptions= {
			edit : function(entity){
				for(var i = 0 ; i < $scope.ficheESG.certifications.length; i++){
					if ($scope.ficheESG.certifications[i].id == entity.id){
						index = i;
						break
					}
				}
				$scope.addCertification(entity,index);
			},
			add : function () {
				$scope.addCertification();
			},
			remove : function(row){
				var message="Do you really want to delete this Certification ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				for(var i=0; i<$scope.ficheESG.certifications.length;i++){
	    				if($scope.ficheESG.certifications[i].id==row.id){
	    					$scope.ficheESG.certifications[i].disabled= true;
	    					certificationsListToDisable.push($scope.ficheESG.certifications[i]);
	    					$scope.ficheESG.certifications.splice(i,1);
	    					break;
	    				}
	    			}
    			})
				
			},
			scrollable:true,
			title : "certifications", 
			content:"certification",
			withFixedHeaderSmall: true,
	}
	
	$scope.incidentsColumnDefs = [
	{
		field : 'date',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy hh:mm a \'',
		headerCellLabel :'DateTime of incident',
		minWidth: '160',
		defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	},
	{
		field : 'type.value',
		displayName:'Type of incident',
		headerCellLabel :'Type of incident',
		minWidth: '160'
	},
	{
		field : 'severity.value',
		displayName:'Severity of incident',
		headerCellLabel :'Severity of incident',
		minWidth: '160'
	},
	{
		field : 'personEnvolved',
		headerCellLabel :'Involved person',
		minWidth: '160'
	},
	{
		field : 'contextualInfos',
		headerCellLabel :'Nar.Cont info',
		minWidth: '160',
		cellFilter: 'htmlToPlaintext',
	},
	{
		field : 'workRelated',
		headerCellLabel :'Work/non-work',
		minWidth: '160'
	},
	{
		field : 'cause',
		headerCellLabel :'Cause of incident',
		minWidth: '140',
		cellFilter: 'htmlToPlaintext',
	},
	{
		field : 'actionsTaken',
		headerCellLabel :'Actions Taken',
		minWidth: '110',
		cellFilter: 'htmlToPlaintext',
	}
	];
	
	$scope.incidentsOptions= {
			edit : function(entity){
				for(var i = 0 ; i < $scope.ficheESG.incidents.length; i++){
					if ($scope.ficheESG.incidents[i].id == entity.id){
						index = i;
						break
					}
				}
				$scope.addIncident(entity,index);
			},
			add : function () {
				$scope.addIncident();
			},
			remove : function(row){
				var message="Do you really want to delete this Incident ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				for(var i=0; i<$scope.ficheESG.incidents.length;i++){
	    				if($scope.ficheESG.incidents[i].id==row.id){
	    					$scope.ficheESG.incidents[i].disabled= true;
	    					incidentsListToDisable.push($scope.ficheESG.incidents[i]);
	    					$scope.ficheESG.incidents.splice(i,1);
	    					break;
	    				}
	    			}
    			})
				
			},
			scrollable:true,
			title: "incidents/accidents", 
			content : "incident",
			withFixedHeaderSmall: true
	}
	
	 /** Solution Temporaire **/
	 
    $scope.$watch("ficheESG.visitHistory",function(){
    	$scope.visitHistoryOptions.getTotalItems = $scope.ficheESG.visitHistory.length; 
    },true);
    
    $scope.$watch("ficheESG.enhancements",function(){
    	$scope.enhancementsOptions.getTotalItems = $scope.ficheESG.enhancements.length; 
    },true);
    
    $scope.$watch("ficheESG.riskRatings",function(){
    	$scope.riskRatingsOptions.getTotalItems = $scope.ficheESG.riskRatings.length; 
    },true);
    
    $scope.$watch("ficheESG.certifications",function(){
    	$scope.certificationsOptions.getTotalItems = $scope.ficheESG.certifications.length; 
    },true);
    
    $scope.$watch("ficheESG.incidents",function(){
    	$scope.incidentsOptions.getTotalItems = $scope.ficheESG.incidents.length; 
    },true);
    
    
    var africinvestEntityFactory = new AfricinvestEntity() ;
//	
//	 $scope.enhancementPaginationOptions={
//				itemsPerPage : 3
//		}
//	 $scope.visitsPaginationOptions={
//				itemsPerPage : 3
//		}
//	 $scope.riskRatingPaginationOptions={
//				itemsPerPage : 3
//		}
//	 $scope.certificationPaginationOptions={
//				itemsPerPage : 3
//		}
//	 $scope.incidentPaginationOptions={
//				itemsPerPage : 3
//		}
	$scope.save = function(){
		$scope.loaderPage = true;
		ficheESGFactory.saveFicheESG($scope.dealId,$scope.ficheESG).then(function(data){
			$scope.loaderPage = false;
			NotificationMsg.successMsg('Success','Fiche ESG was successfully saved');
			$scope.ficheESG=data;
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
	                if(!$scope.ficheESG.documents)
	                	$scope.ficheESG.documents=[];
	                file.documentDto = JSON.parse(response);
	                $scope.ficheESG.documents.push(JSON.parse(response));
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
	    	var filtredArray = $scope.ficheESG.documents.filter(function(item){
	    		if (item.id != documentId)
	    		 return  item;
	    	});
	    	 $scope.ficheESG.caseStudies = filtredArray;
	    }
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
	    
		$scope.getTextEditor = function(field,el){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.ficheESG[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.ficheESG[field] = result;
			})
		}
	  
	    
})