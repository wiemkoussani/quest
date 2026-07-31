app.directive("financialGrid",function($timeout,$window){
	return {
		templateUrl: "/africinvest-erp/v1/app/shared/financialsGrid/financialGrid.html",
		restrict: "E",
		link: function(scope, element) {
			scope.$on('resizewindow', function() {
				 var $dropdown = angular.element(".indicator-dropdown.open");
				 $dropdown.removeClass("open");
		    });
		},
		scope : {
			data : '=',
			param : '=',
			vals: '=',
			comparator:'='
	    },
	    link : function (scope) {
	      
	      /** Function to update column **/
		  scope.updateDomDropDown = function () {
		    $timeout(function(){
		      var dropdownMenu;
		      /** Event listner when bootstrap dropdown opened **/
		      $(".indicator-dropdown").on('show.bs.dropdown', function (e) {
		        dropdownMenu = $(e.target).find('.dropdown-menu');
		        var eOffset = $(e.target).offset();
		        var $btnDropDown = $(this).find(".dropdown-toggle");
		        var checkRightOfElement = $btnDropDown.offset().left < $(window).width() - $btnDropDown.innerWidth() - 15  ;
		        
		        if(($btnDropDown.offset().left >= $(".indicator-container").offset().left) && checkRightOfElement){			        	
		        	$('body').append(dropdownMenu.detach());
		        	dropdownMenu.css({
		        		'display': 'block',
		        		'top': eOffset.top + $(e.target).outerHeight(),
		        		'left': eOffset.left,
		        		'max-height': "234px",
		        		'overflow': "auto",
		        	});
		        }else {
		        	$(this).find('.dropdown-menu').hide();
		        }
		        
		        dropdownMenu.addClass("detatched-dropdown");
		      });
		      
		      /** Event listner when bootstrap dropdown closed **/
		      $(".indicator-dropdown").on('hide.bs.dropdown', function (e) {
		        $(e.target).append(dropdownMenu.detach());
		        dropdownMenu.hide();
		      });
		      
		   });  
		 }
		 
		 /** Event listner when scroll The grid of financials **/
	     $(".indicator-container").scroll(function() {
	       var $ddHolder = $(this).find(".dropdown.open");
	       var $btnDropDown = $($ddHolder).find(".dropdown-toggle");
	       var $listHolder = $(".detatched-dropdown");
	       
		   if ($ddHolder.length > 0) {
		     $listHolder.css({
		        "left": ($btnDropDown.offset().left) + "px"
		     });
		     var checkRightOfElement = $btnDropDown.offset().left > $(window).width() - $btnDropDown.innerWidth() - 15  ;
		     $listHolder.toggleClass("detatched-dropdown-close", $btnDropDown.offset().left < $(this).offset().left || checkRightOfElement);
		   }
		   scope.$apply();
	     });
	     
	     /** Call function in loading page select indicators **/
	     scope.updateDomDropDown();
			   
	    },
	    controller : function($scope,$timeout,$http,Indicators){
			
	    	$scope.tryToChangeMe = function() {
	    		$scope.vals({ firstName : "Anis"});
	    	};
	    	
	    	
			/**prototypes**/
			Number.prototype.numberFormat = function(decimals, dec_point, thousands_sep) {
			    thousands_sep = typeof thousands_sep !== 'undefined' ? thousands_sep : ',';

			    var parts = (this+"").split('.');
			    parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, thousands_sep);
			    
			    return parts.join(".");
			}
			
			/** Initialization **/
			 $scope.scroll ={
			   top: 0,
			   left: 0
			  };
			 
			 $scope.years  = [];
			 $scope.quarters = [];
			 $scope.valuation = ['Difference','Ratio','Variation'];
			 $scope.choosedIndicator = [];
			 $scope.choosedIndicator2 = [];
			 $scope.choosedIndicatorName = [];
			 $scope.choosedIndicatorName2 = [];
			 $scope.choosedYear = [];
			 $scope.choosedYear2 = [];
			 $scope.choosedQuarter = [];
			 $scope.choosedQuarter2 = [];
			 $scope.choosedOperation = [];
			 
			 /** Year list Initialization **/
			 $scope.getYears = function(){
					var year = new Date()
					year = year.getFullYear();
					for(var i=1970; i<=year;i++ ){
						$scope.years.push(i);
					}
				}
			 $scope.getYears();
			 
			 $scope.indic = Indicators.getIndicators();
			 $scope.gridOptions = {
			    customScroller: function myScrolling(uiGridViewport, scrollHandler) {
			      uiGridViewport.on('scroll', function myScrollingOverride(event) {
//			        $scope.scroll.top = uiGridViewport[0].scrollTop;
			        $scope.scroll.left = uiGridViewport[0].scrollLeft;
			        $scope.headerScroll = $(".indicator-container");
			        $scope.headerScroll.scrollLeft($scope.scroll.left) ;
			        scrollHandler(event);
			      });
			    }
			  };
			  
			  $scope.selectedIndicator = 1 ;
			  $scope.nbrOfIndicator = [1,2,3,4,5,6,8,9,10] ;
			  $scope.indicators = new Array(1);
			  
			  $scope.gridOptions.columnDefs = [
			    { name:'company', width:150 , pinnedLeft:true ,indicator : 'company'},
			    { name:'col-1',width:143 ,indicator: {
					'indicator' : '',
					'name' : '',
					'field' : '',
					'type' : ''
				}},
			    { name:'col-2',width:143,indicator: {
					'indicator' : '',
					'name' : '',
					'field' : '',
					'type' : ''
				}},
			    { name:'col-3',width:143,indicator: {
					'indicator' : '',
					'name' : '',
					'field' : '',
					'type' : ''
				}},
			  ];

			  /** Function Call when select indicators **/
			  $scope.selectIndicator = function (indx) {
				if(isNaN($scope.selectedIndicator)){
					$scope.addIndicatorsToGrid(1,indx) ;
				}else if($scope.selectedIndicator < indx){
					$scope.addIndicatorsToGrid($scope.selectedIndicator,indx) ;
				}else if($scope.selectedIndicator > indx){
					$scope.resetAddIndicator();
					$scope.addIndicatorsToGrid(1,indx) ;
				}
			    $scope.selectedIndicator = indx ;
			    $scope.indicators.length = indx;
			    for (var i = 0;i<$scope.indicators.length;i++){
			    	$scope.indicators[i]=i;
			    }
			    $scope.updateDomDropDown();
			    $scope.mappingData($scope.gridOptions.columnDefs);
			  }
			  
			  /** Function that maps the data to the grid cells **/
			  $scope.mappingData = function(columnDef){
				  $scope.dataDef = [];
				  $scope.col = {};
				  for(var j = 0 ; j < $scope.data.length ; j++ ){
					  $scope.col[columnDef[0].name] = $scope.data[j][columnDef[0].indicator].name ;
					  for(var i = 1 ; i < columnDef.length ; i++ ){
						  if(columnDef[i].indicator.type.toLowerCase()  == 'insurance'){
							  for(var k = 0 ; k <  $scope.data[j].insurance.length ; k++ ){
								  var insurance =  $scope.data[j].insurance[k];
								  if(insurance.year == columnDef[i].year && insurance.financialType.value == columnDef[i].quarter && insurance[columnDef[i].indicator.field])
									  $scope.col[columnDef[i].name] = insurance[columnDef[i].indicator.field].numberFormat() ;
							  }
						  }else if(columnDef[i].indicator.type.toLowerCase()  == 'banking'){
							  for(var k = 0 ; k <  $scope.data[j].banking.length ; k++ ){
								  var banking =  $scope.data[j].banking[k];
								  if(banking.year == columnDef[i].year && banking.financialType.value == columnDef[i].quarter && banking[columnDef[i].indicator.field] != null)
									  $scope.col[columnDef[i].name] = banking[columnDef[i].indicator.field].numberFormat() ;
							  }
						  }else if(columnDef[i].indicator.type.toLowerCase()  == 'classic'){
							  for(var k = 0 ; k <  $scope.data[j].classic.length ; k++ ){
								  var classic =  $scope.data[j].classic[k];
								  if(classic.year == columnDef[i].year && classic.financialType.value == columnDef[i].quarter && classic[columnDef[i].indicator.field])
									  $scope.col[columnDef[i].name] =classic[columnDef[i].indicator.field].numberFormat() ;
							  }
						  }
					  }
					  $scope.dataDef.push($scope.col);
					  $scope.col = {};
				  }
				  $scope.gridOptions.data = $scope.dataDef;
				  for(var i = 0; i < $scope.choosedOperation.length; i++){
					  $scope.chooseOperation($scope.choosedOperation[i],i,3);
				  }
				  console.log($scope.gridOptions)
			  }
			  
			  /** Function to add column to ui-grid **/
			  $scope.addIndicatorsToGrid = function (start,end) {
			    var columnsArrayAdded = []; 
			    for (var i = start ; i< end ; i++){
			       var randomColName = $scope.getRandomName (i);
			      columnsArrayAdded.push(...randomColName);
			    }
			    
			    $scope.gridOptions.columnDefs.push (...columnsArrayAdded);

			  }
			  
			  /** Function to return a random name **/ 
			  $scope.getRandomName = function (indx) {
			    var nameColOne = "col-1-" + indx  + "-" + (indx - 1); 
			    var nameColTwo = "col-2-" + indx  + "-" + (indx - 1);
			    var nameColThree = "col-3-" + indx  + "-" + (indx - 1); 
			    var col = [
			      {name: nameColOne,width:143,indicator: {
						'indicator' : '',
						'name' : '',
						'field' : '',
						'type' : ''
					}},
			      {name: nameColTwo,width:143,indicator: {
						'indicator' : '',
						'name' : '',
						'field' : '',
						'type' : ''
					}},
			      {name: nameColThree,width:143,indicator: {
						'indicator' : '',
						'name' : '',
						'field' : '',
						'type' : ''
					}}
			    ];
			    
			    return col ;
			  }
			  
			  /** Select Indicators  **/ 
			  $scope.chooseIndicator = function (i,indicator,col) {
				  $scope.isChoosed = true;
				  if(indicator == 0){
					  $scope.colName = "col-" + col ;
					  if(col == 2){
						  $scope.gridOptions.columnDefs[col].indicator = i;
						  $scope.choosedIndicator2[indicator] = i.indicator;
						  $scope.choosedIndicatorName2[indicator] = i.name ;
					  }
					  else{
						  $scope.gridOptions.columnDefs[col].indicator = i;
						  $scope.gridOptions.columnDefs[col + 1].indicator = i;
						  $scope.choosedIndicator[indicator] = i.indicator;
						  $scope.choosedIndicator2[indicator] = i.indicator;
						  $scope.choosedIndicatorName[indicator] = i.name ;
						  $scope.choosedIndicatorName2[indicator] = i.name ;
					  }
				  }else{
					  $scope.colName = "col-" + col + "-" + $scope.selectedIndicator+ "-" + (indicator-1); 
					  if(col == 2){
						  $scope.gridOptions.columnDefs[col + indicator*3].indicator = i;
						  $scope.choosedIndicator2[indicator] = i.indicator;
						  $scope.choosedIndicatorName2[indicator] = i.name;
					  }
					  else{
						  $scope.gridOptions.columnDefs[col+ indicator*3].indicator = i;
						  $scope.gridOptions.columnDefs[col+ 1 + indicator*3].indicator = i;
						  $scope.choosedIndicator[indicator] = i.indicator;
						  $scope.choosedIndicator2[indicator] = i.indicator;
						  $scope.choosedIndicatorName[indicator] = i.name;
						  $scope.choosedIndicatorName2[indicator] = i.name;
					  }
				  }
			  }
			  
			  /** Select Year  **/ 
			  $scope.chooseYear = function (year,indicator,col) {
				  if(indicator == 0){
					  $scope.colName = "col-" + col ;
					  $scope.gridOptions.columnDefs[col].year = year;
					  if(col == 2){
						  $scope.choosedYear2[indicator] = year;
					  }
					  else{
						  $scope.choosedYear[indicator] = year;
					  }
				  }else{
					  $scope.colName = "col-" + col + "-" + $scope.selectedIndicator+ "-" + (indicator-1); 
					  $scope.gridOptions.columnDefs[col+ indicator*3].year = year;
					  if(col == 2){
						  $scope.choosedYear2[indicator] = year;
					  }
					  else{
						  $scope.choosedYear[indicator] = year;
					  }
						  
				  }
			  }
			  
			  /** Select Report  **/ 
			  $scope.chooseQuarter = function (quarter,indicator,col) {
				  if(indicator == 0){
					  $scope.colName = "col-" + col ;
					  $scope.gridOptions.columnDefs[col].quarter = quarter;
					  if(col == 2){
						  $scope.choosedQuarter2[indicator] = quarter;
					  }
					  else{
						  $scope.choosedQuarter[indicator] = quarter;
					  }
				  }else{
					  $scope.colName = "col-" + col + "-" + $scope.selectedIndicator+ "-" + (indicator-1); 
					  $scope.gridOptions.columnDefs[col+ indicator*3].quarter = quarter;
					  if(col == 2){
						  $scope.choosedQuarter2[indicator] = quarter;
					  }
					  else{
						  $scope.choosedQuarter[indicator] = quarter;
					  }
						  
				  }
			  }
			  
			  /** Select Operation  **/ 
			  $scope.chooseValuation = function (operation,indicator,col) {
				  $scope.choosedOperation[indicator] = operation;
			  }
			  
			  /** Calculate the data in the grid with the corresponding Operation  **/ 
			  $scope.chooseOperation = function (operation,indicator,col) {
				  if(indicator == 0){
					  $scope.colName = "col-" + col ;
					  $scope.indicatorFirstValueName = "col-" + (col-2) ;
					  $scope.indicatorSecondValueName = "col-" + (col-1) ;
				  }else{
					  $scope.colName = "col-" + col + "-" + indicator + "-" + (indicator-1); 
					  $scope.indicatorFirstValueName = "col-" + (col-2) + "-" + indicator + "-" + (indicator-1);
					  $scope.indicatorSecondValueName = "col-" + (col-1) + "-" + indicator + "-" + (indicator-1);
				  }
				  for(var i = 0; i < $scope.gridOptions.data.length; i++ ){
					  if($scope.gridOptions.data[i][$scope.indicatorFirstValueName] == null || $scope.gridOptions.data[i][$scope.indicatorSecondValueName] == null){
						  $scope.gridOptions.data[i][$scope.colName] = 'N/A';
					  }else{
						  var indicatorFirstValue = Number($scope.gridOptions.data[i][$scope.indicatorFirstValueName].split(',').join(''));
						  var indicatorSecondValue = Number($scope.gridOptions.data[i][$scope.indicatorSecondValueName].split(',').join(''));
						  if(operation == "Difference"){
								  $scope.gridOptions.data[i][$scope.colName] = (indicatorSecondValue - indicatorFirstValue).numberFormat();
						  }else if(operation == "Ratio"){
								  $scope.gridOptions.data[i][$scope.colName] = Number((indicatorSecondValue / indicatorFirstValue ).toFixed(2)).numberFormat();
						  }else{
								  $scope.gridOptions.data[i][$scope.colName] = ((( indicatorSecondValue - indicatorFirstValue)/indicatorFirstValue) * 100).toFixed(2) + '%'; 
						  }
					  }
					  
				}
			  }
			  
			  /** Function to reset the  table **/
			  $scope.resetAddIndicator = function () {
			    $scope.indicators.length = 1 ;
			    $scope.selectedIndicator = 1 ;
			    $scope.choosedIndicator = [];
			    $scope.choosedIndicator2 = [];
			    $scope.choosedIndicatorName = [];
			    $scope.choosedIndicatorName2 = [];
			    $scope.choosedYear = [];
			    $scope.choosedYear2 = [];
			    $scope.choosedQuarter = [];
			    $scope.choosedQuarter2 = [];
			    $scope.choosedOperation
			    $scope.gridOptions.columnDefs = [
			      { name:'company', width:150 , pinnedLeft:true , indicator:'company'},
			      { name:'col-1',width:143,indicator: {
						'indicator' : '',
						'name' : '',
						'field' : '',
						'type' : ''
					}},
			      { name:'col-2',width:143,indicator: {
						'indicator' : '',
						'name' : '',
						'field' : '',
						'type' : ''
					}},
			      { name:'col-3',width:143,indicator: {
						'indicator' : '',
						'name' : '',
						'field' : '',
						'type' : ''
					}},
			    ];
			  }
			  
	/********************************************Export Financials**********************************************************/
			  /****set financialsToExport Object****/
			  
			 var fillObject=function () {
				  var financialsToExport = 
				  {
				    upperContent:
				     [
				       {
				        indic :undefined,
				        secondIndic:undefined,
				        year:undefined,
				        secondYear:undefined,
				        report:undefined,
				        secondReport:undefined,
				        valuation:undefined
				       }
				  ],
				  downerContent :
					  [
						{
						 company:[],
						 comparisonResult:[[]]
						}
					  ]
		         };
				  /**set upperContent**/
				  for(var i= 0;i<$scope.selectedIndicator;i++)
				  {
					  financialsToExport.upperContent[i]={};
					  
					  var currentUpperContent = financialsToExport.upperContent[i];
					  
					  currentUpperContent.indic=$scope.choosedIndicatorName[i];
					  currentUpperContent.secondIndic=$scope.choosedIndicatorName2[i];
					  currentUpperContent.year=$scope.choosedYear[i];
					  currentUpperContent.secondYear=$scope.choosedYear2[i];
					  currentUpperContent.report=$scope.choosedQuarter[i];
					  currentUpperContent.secondReport=$scope.choosedQuarter2[i];
					  currentUpperContent.valuation=$scope.choosedOperation[i];
				 }
				
				  /**set downerContent**/
				for(var i= 0;i<$scope.gridOptions.data.length;i++)
				{
				     financialsToExport.downerContent[i]={};
				     var currentDownerContent=financialsToExport.downerContent[i];
				     currentDownerContent.company=$scope.gridOptions.data[i].company;
				     currentDownerContent.comparisonResult = [];
					 
				     currentDownerContent.comparisonResult.push($scope.gridOptions.data[i]["col-1"]);
				     currentDownerContent.comparisonResult.push($scope.gridOptions.data[i]["col-2"]);
				     currentDownerContent.comparisonResult.push($scope.gridOptions.data[i]["col-3"]);
					 
					 if($scope.selectedIndicator>1){
						 for(var k= 1;k<$scope.selectedIndicator;k++){
							 currentDownerContent.comparisonResult.push($scope.gridOptions.data[i]["col-1" + "-" + k + "-" + (k-1)]);
							 currentDownerContent.comparisonResult.push($scope.gridOptions.data[i]["col-2"+ "-" + k + "-" + (k-1)]);
							 currentDownerContent.comparisonResult.push($scope.gridOptions.data[i]["col-3"+ "-" + k + "-" + (k-1)]);
						 }}
				  } 
				
				  return financialsToExport;
			  }
			    /****convert Upper Object To CSV****/
//			  var convertUpperObjectToCSV=function (args) {
//				   console.log('enter convert upper');
//				   var result; 
//				   var columnDelimiter=','; 
//				   var lineDelimiter='\n';
//				   result = '';
//				   var financialsToExport = args.data;
//				   for (var i = 0; i <financialsToExport.upperContent.length ; i++){
//					   var upperCurrentContent = financialsToExport.upperContent[i];
//					   result+='';
//					   result += columnDelimiter;
//					   result+=upperCurrentContent.indic;
//					   result += columnDelimiter;
//					   result+=upperCurrentContent.secondIndic;
//					   result += columnDelimiter;
//					   result+="";
//				   }
//					   result += lineDelimiter;
//					   
//				   for (var i = 0; i <financialsToExport.upperContent.length ; i++)
//				   {
//					   result+='';
//					   var upperCurrentContent = financialsToExport.upperContent[i];
//					   result += columnDelimiter;
//					   result += upperCurrentContent.year;
//					   result += columnDelimiter;
//					   result += upperCurrentContent.secondYear;
//					   result += columnDelimiter;
//					   result+="";
//				   }
//					   result += lineDelimiter;
//					   result+="";				
//					   result += columnDelimiter;
//					   
//				   for (var i = 0; i <financialsToExport.upperContent.length ; i++)
//				   {
//				       var upperCurrentContent = financialsToExport.upperContent[i];
//					   result+=upperCurrentContent.report;
//					   result += columnDelimiter;
//					   result+=upperCurrentContent.secondReport;
//					   result += columnDelimiter;
//					   result+=upperCurrentContent.valuation;
//					   result += columnDelimiter;
//				    }
//					   result+=lineDelimiter;
//					   
//				   console.log(result)
//			        return result;
//			    }
			  /******************************************/
			  var convertUpperObjectToCSV=function (args) {
				   console.log('enter convert upper');
				   var indicators = ''; 
				   var years = '';
				   var reports = '';
				   var columnDelimiter=','; 
				   var lineDelimiter='\n';
				   var result = 'sep = , \n';
				   var financialsToExport = args.data;
				   for (var i = 0; i <financialsToExport.upperContent.length ; i++){
					   var upperCurrentContent = financialsToExport.upperContent[i];
					   indicators+='';
					   indicators += columnDelimiter;
					   indicators+=upperCurrentContent.indic;
					   indicators += columnDelimiter;
					   indicators+=upperCurrentContent.secondIndic;
					   indicators += columnDelimiter;
					   indicators+="";
					   
					   years+='';
					   years += columnDelimiter;
					   years+=upperCurrentContent.year;
					   years += columnDelimiter;
					   years+=upperCurrentContent.secondYear;
					   years += columnDelimiter;
					   years+="";
					   
					   reports += columnDelimiter;
					   reports +=upperCurrentContent.report;
					   reports += columnDelimiter;
					   reports +=upperCurrentContent.secondReport;
					   reports += columnDelimiter;
					   reports +=upperCurrentContent.valuation;
				   }
				   indicators += lineDelimiter;
				   years += lineDelimiter;
				   reports += lineDelimiter;
				   result += indicators;
				   result += years;
				   result += reports;
			       return result;
			    }
			  
			  /******************************************/
			   /****convert Downer Object To CSV****/
			   
			   var convertDownerObjectToCSV=function (args) {
				   console.log('enter convert downer');
				   var result;
				   var columnDelimiter=','; 
				   var lineDelimiter='\n';
				   result = '';
				   var financialsToExport = args.data;
				   for (var i = 0; i <financialsToExport.downerContent.length ; i++)
				   {
					  var downerCurrentContent = financialsToExport.downerContent[i];
					  result+=downerCurrentContent.company;
					  console.log(result);
					  result += columnDelimiter;
			     	  for (var j = 0; j <financialsToExport.downerContent[i].comparisonResult.length ; j++)
					  {
                         result+=downerCurrentContent.comparisonResult[j];
                         result+=columnDelimiter;
				      }
				      result+=lineDelimiter;
			        }
			        return result;
			    }
			   /*******main export function : downloadCSV*******/
			   
			   $scope.downloadCSV= function (args) {
			        var data, filename, link;
                    var csv='';
			        var financialsToExport = fillObject();
			        
			        var csvUpperObject = convertUpperObjectToCSV({
			            data: financialsToExport
			        });
			        var csvDownerObject = convertDownerObjectToCSV({
			            data: financialsToExport
			        });
			        csv=csvUpperObject.concat(csvDownerObject);
			        console.log(csv);
			        if (csv == null) return;

			        filename = args.filename || 'export.csv';

			        if (!csv.match(/^data:text\/csv/i)) {
			            csv = 'data:text/csv;charset=utf-8,' + csv;
			        }
			        
			        data = encodeURI(csv);

			        link = document.createElement('a');
			        link.setAttribute('href', data);
			        link.setAttribute('download', filename);
			        link.click();
			    }
			   /********set ListComparatorDowner******************************************************************************************/ 
			   $scope.setListComparatorDowner = function(){
					var listComparatorDowner=[];
					
					for(var i=1 ;i<$scope.gridOptions.columnDefs.length;i++){
						var firstBloc={indicator:undefined,quarter:undefined,year:undefined};
						var secondBloc={indicator:undefined,quarter:undefined,year:undefined};
						var comparatorDowner={firstBloc:undefined,secondBloc:undefined,operation:undefined};
						firstBloc.indicator = $scope.gridOptions.columnDefs[i].indicator.field;
						firstBloc.quarter = $scope.gridOptions.columnDefs[i].quarter;
						firstBloc.year = $scope.gridOptions.columnDefs[i].year;
						secondBloc.indicator = $scope.gridOptions.columnDefs[i+1].indicator.field;
						secondBloc.quarter = $scope.gridOptions.columnDefs[i+1].quarter;
						secondBloc.year = $scope.gridOptions.columnDefs[i+1].year;
						comparatorDowner.firstBloc = firstBloc;
						comparatorDowner.secondBloc = secondBloc;
						listComparatorDowner.push(comparatorDowner);
						i+=2;
						
					}
					for(var i=0;i<$scope.choosedOperation.length;i++){
						listComparatorDowner[i].operation = $scope.choosedOperation[i];
					}
					$scope.vals(listComparatorDowner);
//					$scope.resetAddIndicator();
			  }
			  var getIndicator = function(field){
				  for(var i=0;i<$scope.indic.length;i++){
					  if($scope.indic[i].field == field)
						  return $scope.indic[i];
				  }
				  return null;
			  }
			  var parametersMapping = function(parameters){
				  console.log(parameters);
				  $scope.selectIndicator(parameters.length);
				  for(var i=0;i<parameters.length;i++){
					  $scope.chooseValuation(parameters[i].operation,i,3);
					  var frstIndicator = getIndicator(parameters[i].firstBloc.indicator);
					  $scope.chooseIndicator(frstIndicator,i,1);
					  $scope.chooseYear(parameters[i].firstBloc.year,i,1);
					  $scope.chooseQuarter(parameters[i].firstBloc.quarter,i,1);
					  var scdIndicator = getIndicator(parameters[i].secondBloc.indicator);
					  $scope.chooseIndicator(scdIndicator,i,2);
					  $scope.chooseYear(parameters[i].secondBloc.year,i,2);
					  $scope.chooseQuarter(parameters[i].secondBloc.quarter,i,2);
				  }
			  } 
			 /** Watch on the data to initialize the grid with companies at first **/
			 $scope.$watch("data",function(){
				 $scope.resetAddIndicator();
			       $scope.selectIndicator(1);
				   $scope.quarters = $scope.param.financialType;
				   $scope.selectedIndicator = 1; 
				   if($scope.comparator){
					   parametersMapping($scope.comparator);
				   }
				   if($scope.data.length == 0) {
					   $scope.gridHeight= "auto";
				   }else {
					   $scope.gridHeight = String(36*$scope.data.length+15) + "px";
				   }
			 }); 
	    }
	}
});

