app.directive('treeSectorComponent',function($timeout,$document){
	return {
		templateUrl: '/africinvest-erp/v1/app/shared/treeSectorComponent/treeSectorComponent.html',
		restrict: 'E',
		scope : {
			model :'=',
			sectors :'=',
			isRequired:'=?',
			isFullPercentageSector :'=?',
			showPercentage:'=?',
			showLastLevelSector:'=?',

	    },
	    link : function(scope,elem){
	    	
	    	/**  Fn to close the tree control **/
	    	scope.hideTree = function() {
	    		var treeControl = elem.find('treecontrol');
    			var closeIconTree = angular.element('tree-sector-component .close-icon');
    			
    			treeControl.removeClass("fadeInUp").addClass("fadeOut");
    			closeIconTree.removeClass("fadeInUp").addClass("fadeOut");	    			
    			
    			scope.openTree = false ;
	    	}
	    	
	    	/** open && close state of tree **/
	    	scope.stateTreeControl = function () {
	    		scope.openTree = !scope.openTree ;
	    		if(!scope.openTree) { 
	    			scope.hideTree();
	    		}
	    	}
	    	
	    	$document.on('click',function(e){
	    		if(!$(e.target).closest('tree-sector-component').length){
	    			scope.hideTree();
	    			$timeout(function(){
	    				scope.$apply();
	    			});
	    		}
	    	});
	    	
	    	/** close dropdown list while tabulation **/
	    	$document.on('focus click', 'input, textarea, button',function(e){
	    		if(!$(e.target).closest('tree-sector-component').length){
	    			scope.hideTree();	
	    			$timeout(function(){
	    				scope.$apply();
	    			});
	    		}
	    	});
	    },
	    controller :function($scope,$filter){
	    	
	    	$scope.selectedSectors = {result:[]}; 
	    	$scope.sum=0;
	     	$scope.isFullPercentageSector=false;
	    	
	    	$scope.$watch('sectors',function(){
	    		if($scope.sectors){
	    			$scope.sectorParameters = [];
	    			$scope.sectorList = [];
	    			$scope.treeData = [];
	    			
	    			for (var i=0; i<$scope.sectors.length;i++){
	    				var sectorDto = $scope.sectors[i];
	    				var sector = { id : sectorDto.id, name :sectorDto.name, children : [] ,level:1};
	    				for(var j=0;j< sectorDto.groupIdustries.length;j++){
	    					if(sectorDto.groupIdustries[j].active){
	    						var groupIndustry = {id : sectorDto.groupIdustries[j].id, name :sectorDto.groupIdustries[j].name, children : [],level:2};
	    						var industries = sectorDto.groupIdustries[j].industries;
	    						for (var k = 0;k<industries.length;k++){
	    							if(industries[k].active){
	    								var industry = {id : industries[k].id, name : industries[k].name, children : [],level:3} ;
	    								var subIdustries = industries[k].subIdustries;
	    								for (var h=0;h<subIdustries.length;h++){
	    									if(subIdustries[h].active){
	    										var subIdustry = {id : subIdustries[h].id, name :subIdustries[h].name, children : [],level:4 } ;
	    										industry.children.push(subIdustry);
	    										
	    										var sectorParameter = {id:subIdustries[h].id, name :subIdustries[h].name,level:4} ;
	    										$scope.sectorParameters.push(sectorParameter);
	    										
	    									}
	    								}
	    								var sectorParameter = {id : industry.id, name : industry.name,level:3}
	    								$scope.sectorParameters.push(sectorParameter);
	    								
	    								groupIndustry.children.push(industry) ;
	    								
	    							}
	    						}
	    						var sectorParameter= {id : groupIndustry.id, name :groupIndustry.name,level:2} ;
	    						$scope.sectorParameters.push(sectorParameter);
	    						sector.children.push(groupIndustry);
	    						
	    					}
	    				}
	    				var sectorParameter ={id:sector.id, name:sector.name,level:1} ;
	    				$scope.sectorParameters.push(sectorParameter);
	    				$scope.treeData.push(sector);
	    			}
	    		}
	    	})
	    	
	    		    	/***	***/
	    	$scope.$watch('model',function(newModel,oldModel){
	    		if(oldModel){
	    			for (var i = 0; i < oldModel.length; i++) {
		    			 if(!(($filter("filter")(newModel, {name:oldModel[i].name})).length)){ 
		    				 oldModel[i].percent="";
		    			 }
		    		 }
	    		}
	    		
	    		
	    		if($scope.model)
	    			$scope.selectedSectors.result = $scope.model ;
	    		//if($scope.sum){
	    			$scope.sum=0;
	    			if(newModel){
	    				for(var i = 0; i<newModel.length;i++){
		    				$scope.sum+=parseInt(newModel[i].percent);
		    			}
	    			}
	    			//}
	    			if($scope.sum==100){
	    				$scope.isFullPercentageSector=true;
	    				$scope.$emit('isFullPercentageSectorChanged', $scope.isFullPercentageSector);
	    			}
	    			else{
	    				$scope.isFullPercentageSector=false;
	    				$scope.$emit('isFullPercentageSectorChanged', $scope.isFullPercentageSector);
	    			}
	    	});
	    	
	    	$scope.$watch('selectedSectors.result',function(){
	    		if($scope.selectedSectors.result){
	    			$scope.model = $scope.selectedSectors.result;
	    		}
	    		if($scope.treeData){
	    		for(var i = 0; i<$scope.treeData.length;i++){
	    			var sector=$scope.treeData[i];
	    			var selectedSector=($filter("filter")($scope.selectedSectors.result, {name:sector.name}))[0];
	    			if(selectedSector)
	    				sector.percent=selectedSector.percent;
	    			
	    			for(var j=0;j<sector.children.length;j++){
	    				var groupIndustry=sector.children[j];
	    				var selectedGroupIndustry=($filter("filter")($scope.selectedSectors.result,{name:groupIndustry.name}))[0];
	    				if(selectedGroupIndustry)
		    				groupIndustry.percent=selectedGroupIndustry.percent;
	    				
	    				for(var k=0;k<groupIndustry.children.length;k++){
	    					var industry=groupIndustry.children[k];
	    					var selectedIndustry=($filter("filter")($scope.selectedSectors.result,{name:industry.name}))[0];
	    					if(selectedIndustry)
			    				industry.percent=selectedIndustry.percent;
	    					
	    					for(var l=0;l<industry.children.length;l++){
		    					var subIndustry=industry.children[l];
		    					var selectedSubIndustry=($filter("filter")($scope.selectedSectors.result,{name:subIndustry.name}))[0];
		    					if(selectedSubIndustry)
				    				subIndustry.percent=selectedSubIndustry.percent;
		    				}
	    				}
	    				
	    			}
	    			
	    		}
	    		}
	    		
	    		
	    	})
	    	
	    	/** Get word **/ 
	    	$scope.getPattern = function (pattern) {
	    		if (pattern) 
	    			$scope.sectorList = $scope.sectorParameters;
	    		else 
	    			$scope.sectorList = [];
	    	}
	    	
	    	/***	push select element of tree in ui select ***/
	    	$scope.showSelected=function(node){
	    		if(($scope.showLastLevelSector && node.level==4)|| !$scope.showLastLevelSector){
	    			if($scope.selectedSectors.result && !$scope.selectedSectors.result.length)
						$scope.selectedSectors.result= [];
					if(!$scope.existInList(node,$scope.selectedSectors.result))
						$scope.selectedSectors.result.push(node);
	    		}
	    							
	    	};
	    	
	    	 /****	Country tree 	***/
			$scope.existInList = function (element,list){
			    for(var i=0; i<list.length;i++){
			      if(list[i].id===element.id && list[i].name===element.name)
			        return true ; 
			    }
			    return false ;
			};
			$scope.showInput = function (){
				$scope.showInputPercentage=true;
			}
			$scope.addPercent = function (element){
				$scope.showInputPercentage=false;
				$scope.sum=0;
				$filter("filter")($scope.selectedSectors.result, {name:element.name})[0].percent=element.percent;
				for(var i=0;i<$scope.selectedSectors.result.length;i++){
					if(typeof($scope.selectedSectors.result[i].percent)!="undefined"){
						$scope.sum+=$scope.selectedSectors.result[i].percent;}
				}
				if($scope.sum==100){
					$scope.isFullPercentageSector=true;
					$scope.$emit('isFullPercentageSectorChanged', $scope.isFullPercentageSector);
				}
				else{
					$scope.isFullPercentageSector=false;
					$scope.$emit('isFullPercentageSectorChanged', $scope.isFullPercentageSector);
				}
			};
	    	
	    	
	    	
	    }
	}
})