app.directive("customGrid", function($timeout, $location, $filter, $state) {
	return {
		templateUrl : '/africinvest-erp/v1/app/shared/customGrid/customGrid.html',
		restrict : 'E',
		scope : {
			columnDefs : '=',
			data : '=',
			id : '@',
			options : '=?',
			paginationOptions : '=?',
			control : '=',
			theme : '@',
			showFooter : "=",
			exporterFileName : '=?',
			totals : "=",
			pageSize : "=?"
		},
		controller : function($scope, $window, $document, uiGridConstants, $timeout, $interval, gridHeaderService) {
			/** Current path **/
			$scope.filtersMap = new Map();
			/** Get the current url && reload page **/
			$scope.optionsPages = [ 20, 40, 60 ];
			var pageSize = 20 ;
			if( $scope.pageSize !=undefined){
				pageSize = $scope.pageSize;
			}
			$scope.paginationPerPage = {
				items : pageSize
			};		
				
			$scope.reloadGrid = function() {
				$scope.paginationOptions.itemsPerPage = $scope.paginationPerPage.items ;
				$scope.gridOptions.paginationPageSize = $scope.paginationPerPage.items ;
				$scope.paginationOptions.getPage();
				$scope.customPagination();
				$scope.gridApi.pagination.seek(1);
			};

			/** Date picker **/
			$scope.dateOptions = {
				formatYear : 'yy',
				startingDay : 1,
				showWeeks : false
			};
			//control data
			var isFiltered = false;
			//==================================================	Pagination function		===========================================================
			/**utils Methods**/
			$scope.getPagesArray = function(number) {
				return new Array(number);
			}

			/** Add event listener to paginate items in page **/
			$scope.$on('paginate', function(e, toDirectionPage) {
				if (toDirectionPage == 'next') {
					$scope.gridApi.pagination.nextPage();
				} else {
					$scope.gridApi.pagination.previousPage();
				}
			});

			$scope.$watch('showFooter', function() {
				if ($scope.showFooter) {
					$scope.gridOptions.showColumnFooter = $scope.showFooter;
				} else {
					$scope.gridOptions.showColumnFooter = false;
				}
			}, true);

			//fixing the case if data = []
			$scope.$watch('data', function() {
				if (!isFiltered) {
					$scope.gridOptions.data = $scope.data;
				}
				isFiltered = false;
			}, true);

			/** Contact grid relations && activities **/
			$scope.$watch("options", function() {
				if ($scope.options.title == "relations") {
					if ($scope.options.getTotalItems > 3) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 3) + ($scope.options.getTotalItems % 3 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				} else if ($scope.options.title == "activities") {
					if ($scope.options.getTotalItems > 4) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 4) + ($scope.options.getTotalItems % 4 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				} else if ($scope.options.title == "visits history") {
					if ($scope.options.getTotalItems > 3) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 3) + ($scope.options.getTotalItems % 3 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				} else if ($scope.options.title == "certifications") {
					if ($scope.options.getTotalItems > 3) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 3) + ($scope.options.getTotalItems % 3 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				} else if ($scope.options.title == "incidents/accidents") {
					if ($scope.options.getTotalItems > 3) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 3) + ($scope.options.getTotalItems % 3 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				} else if ($scope.options.title == "enhancement/improvements") {
					if ($scope.options.getTotalItems > 3) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 3) + ($scope.options.getTotalItems % 3 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				} else if ($scope.options.title == "risk rating") {
					if ($scope.options.getTotalItems > 3) {
						$scope.pages = [ 1, 2, 3, 4, 5 ];
						$scope.prevEllipsis = false ;
						$scope.nextEllipsis = true ;
						$scope.totalPages = Math.floor($scope.options.getTotalItems / 3) + ($scope.options.getTotalItems % 3 != 0 ? 1 : 0);
						if ($scope.totalPages < 5) {
							var pos = $scope.pages.indexOf($scope.totalPages);
							$scope.nextEllipsis = false ;
							$scope.pages.fill(0, pos + 1);
						}
					}
				}
			}, true);

			/** Initialize ellipsis items dots And pages array **/
	    	$scope.$watch("paginationOptions.totalItems",function(){
	    		$scope.customPagination();
	    		$scope.currentPage = $scope.pages[0];
	    	})
	    	
			$scope.customPagination = function() {
				$scope.pages = [ 1, 2, 3, 4, 5 ];
				$scope.prevEllipsis = false ;
				$scope.nextEllipsis = true ;
				if ($scope.paginationOptions) {
					$scope.totalPages = Math.ceil($scope.paginationOptions.totalItems / $scope.paginationOptions.itemsPerPage);
				}
				;

				if ($scope.totalPages < 5) {
					var pos = $scope.pages.indexOf($scope.totalPages);
					$scope.nextEllipsis = false ;
					$scope.pages.fill(0, pos + 1);
				}
				;

				/** Increment Array 1 **/
				$scope.fillIncrementArray = function() {
					var count = $scope.pages[$scope.pages.length - 1];
					$scope.pages = $scope.pages.map(function(item) {
						count++ ;
						item = count ;
						return item;
					});
				};
			};

			$scope.customPagination();

			/**  Next Dots Pagination **/
			$scope.nextStepPagination = function() {
				$scope.fillIncrementArray();
				if ($scope.totalPages <= $scope.pages[$scope.pages.length - 1]) {
					var pos = $scope.pages.indexOf($scope.totalPages);
					$scope.pages.fill(0, pos + 1);
					$scope.nextEllipsis = false ;
				}
				;
				$scope.currentPage = $scope.pages[0];
				$scope.prevEllipsis = ($scope.pages[0] > 1) ;

				$scope.gridApi.pagination.seek($scope.currentPage);
			}

			/**  Pred Dots Pagination **/
			$scope.predStepPagination = function() {
				var count = $scope.pages[0];
				var step = count - $scope.pages.length;
				var prevTab = [];
				if (count > 1) {
					for (step; step < count; step++) {
						prevTab.push(step);
					}
					$scope.pages = prevTab;
				}
				if ($scope.pages[0] == 1)
					$scope.prevEllipsis = false ;
				if ($scope.pages[$scope.pages.length - 1] < $scope.totalPages)
					$scope.nextEllipsis = true ;

				$scope.currentPage = $scope.pages[$scope.pages.length - 1];
				$scope.gridApi.pagination.seek($scope.currentPage);
			}
			//==========================================================================================================================================

			/****	initialize grid  	***/
			$scope.initializeGrid = function() {
				$scope.filtersMap = new Map();
				$scope.showGroupHeaderNames = true ;
				$scope.initGroupHeaderNames = true;
				$scope.currentPage = 1;
				$scope.gridOptions = {
					//==============================	Export grid	==========================================
					exporterCsvFilename : $scope.exporterFileName ? $scope.exporterFileName + '.csv' : 'myFile.csv',
					exporterIsExcelCompatible : true,
					exporterMenuPdf : false,
					exporterMenuExcel : false,
					//					showGridFooter: true,
					showColumnFooter : undefined,
					//exporterMenuVisibleData: false,
					exporterMenuAllData : false,
					exporterPdfDefaultStyle : {
						fontSize : 9,
						alignment : 'left'
					},
					exporterPdfTableHeaderStyle : {
						fontSize : 10,
						bold : true,
						italics : true,
						alignment : 'left'
					},
					//				    exporterPdfHeader: { text: "My Header", style: 'headerStyle' },
					exporterPdfFooter : function(currentPage, pageCount) {
						return {
							text : currentPage.toString() + ' of ' + pageCount.toString(),
							style : 'footerStyle'
						};
					},
					exporterPdfCustomFormatter : function(docDefinition) {
						docDefinition.styles.headerStyle = {
							fontSize : 22,
							bold : true
						};
						docDefinition.styles.footerStyle = {
							fontSize : 10,
							bold : true
						};
						return docDefinition;
					},
					exporterPdfOrientation : 'portrait',
					//				    exporterPdfPageSize: 'LETTER',
					exporterPdfMaxGridWidth : 500,
					exporterCsvLinkElement : angular.element(document.querySelectorAll(".custom-csv-link-location")),
					onRegisterApi : function(gridApi) {
						$scope.gridApi = gridApi;
					},
					exporterFieldCallback : function(grid, row, col, value) {
						if (col.colDef.type === 'object') {
							var ret = "";
							if (value) {
								for (var i = 0; i < value.length; i++) {
									ret = ret + grid.appScope[col.field](value[i]) + ', ';
								}
								value = ret;
							}
						} else if (col.colDef.cellTemplate == 'ui-grid/date-cell' || col.colDef.cellFilter == 'date:\'dd/MM/yyyy\'') {
							value = $filter('date')(value, 'dd/MM/yyyy');
						} else if (col.colDef.cellFilter == 'date:\'dd/MM/yyyy hh:mm a \'') {
							value = $filter('date')(value, 'dd/MM/yyyy hh:mm a');
						} else if (col.colDef.cellFilter == 'htmlToPlaintext') {
							value = $filter('htmlToPlaintext')(value, '');
						} else if (col.colDef.type == 'number') {
							if (parseInt(value) == value) {
								value = $filter('number')(value, '');
							} else {
								value = $filter('number')(value, 3);
							}
						}
						return value;
					},
					exporterSuppressColumns : [ "Options" ],
					//==========================================================================================
					enableColumnMenus : false,
					gridMenuShowHideColumns : true,
					enableVerticalScrollbar : 1,
					enableHorizontalScrollbar : 0,
					enableGridMenu : true,
					enableColumnResizing : true,
					minRowsToShow : 3,
					rowHeight : '35px',
					enableSorting : true,
					// enableFiltering: false,
					//showGridFooter: false,
					enablePaginationControls : false,
					//				    gridFooterTemplate: '<p class="rows-empty">'+
					//				    					'<i class="fa fa-exclamation-circle" aria-hidden="true"></i>'+
					//				    					'<b>No data</b></p>',
					rowTemplate : "<div ng-dblclick=\"grid.appScope.edit(row.entity)\" ng-repeat=\"(colRenderIndex, col) in colContainer.renderedColumns track by col.colDef.name\" class=\"ui-grid-cell\" ng-class=\"{ 'ui-grid-row-header-cell': col.isRowHeader }\" ui-grid-cell ></div>",
					treeRowHeaderAlwaysVisible : false,
					customScroller : function myScrolling(uiGridViewport, scrollHandler) {
						uiGridViewport.on('scroll', function myScrollingOverride(event) {
							$scope.scrollLeft = uiGridViewport[0].scrollLeft;
							$scope.headerGroupContainer = $(".header-group-container");
							$scope.headerGroupContainer.scrollLeft($scope.scrollLeft) ;
							scrollHandler(event);
						});
					},
					appScopeProvider : {
						showMenu : function(col) {
							$scope.showMenu(col);
						},
						getSorter : function(col) {
							return $scope.sorter;
						},
						getCurrentColumn : function(col) {
							return col;
						},
						sort : function(col) {
							$scope.doSort(col);
						},
						//to show the sorter icone
						showSortIcone : function(col) {
							return [ undefined, false ].indexOf(col.colDef.disableSortArrow) > -1 ? true : false;

						},
						//to show the filter icone
						showFilterIcone : function(col) {
							if ($scope.filtersMap.get(col.field))
								return true;
							else
								return false;

						},
						getNmbrRow : function(col) {
							$scope.calculateNbrRows(col);
							return true;
						},
						renderColumns : function() {
							return $scope.groups;
						},
						getTotal : function(rowName) {
							return $scope.totals[rowName];
						},
					},
					onRegisterApi : function(gridApi) {
						$scope.gridApi = gridApi;
						//					    
						gridApi.pagination.on.paginationChanged($scope, function(newPage, pageSize) {
							$scope.currentPage = newPage ;
							if ((newPage - 1) == $scope.pages[$scope.pages.length - 1]) {
								$scope.nextStepPagination();
							}

							if ((newPage + 1) == $scope.pages[0]) {
								$scope.predStepPagination();
							}
							;

							$scope.gridOptions.paginationPageSize = $scope.paginationOptions.itemsPerPage;
							if ($scope.paginationOptions.getPage) {
								$scope.paginationOptions.getPage(newPage);
								$scope.filtersMap = new Map();
							}
							else
								console.log('Please set getPage function');
						});
						
//						$scope.$watch("paginationOptions.getPage",function(){
//				    		$scope.gridApi.pagination.seek($scope.currentPage);
//				    	})
						$scope.gridApi.core.on.rowsRendered($scope, function() {
							$timeout(function() {
								$scope.headerGroupNames = $scope.renderGroupHeader($scope.gridApi.grid.columns);
								if ($scope.options.onRenderRowsAction) {
									$scope.options.onRenderRowsAction();
								}
								if ($scope.options.withFixedHeader) {
									$scope.gridHeight = String(38 * 15) + "px";
									angular.element(".scrollable .ui-grid-viewport").addClass($scope.showFooter ? 'fixedHeaderWithAggregationRow' : 'fixedHeader');
								}
								if ($scope.options.withFixedHeaderSmall) {
									$scope.gridHeight = String(60) + "px";
									angular.element(".scrollableSmall .ui-grid-viewport").addClass($scope.showFooter ? 'fixedHeaderWithAggregationRow' : 'fixedHeader');;
								}
								if ($scope.options.withFixedHeaderSmallShareholding) {
									$scope.gridHeight = String(60) + "px";
									angular.element(".scrollableSmall-shareholding .ui-grid-viewport").addClass($scope.showFooter ? 'fixedHeaderWithAggregationRow' : 'fixedHeader');;
								}
							});
						});

					},
					// reset button
					gridMenuCustomItems : [
						{
							icon : 'fa fa-refresh',
							title : 'Reset grid',
							action : function($event) {
								$scope.resetGrid();
							}
						},
					]
				};

				//	initialize column defs
				if ($scope.columnDefs) {
					for (var i = 0; i < $scope.columnDefs.length; i++) {
							if (!$scope.columnDefs[i].headerGroup) {
							$scope.columnDefs[i].headerCellTemplate = gridHeaderService.getGridHeaderTemplate($scope.columnDefs[i].headerCellLabel);
							//							$scope.columnDefs[i].name = $scope.columnDefs[i].headerCellLabel;
							if ($scope.columnDefs[i].columnFunctions) {
								for (var option in $scope.columnDefs[i].columnFunctions) {
									$scope.gridOptions.appScopeProvider[option] = $scope.columnDefs[i].columnFunctions[option];
								}
							}
							//disable sort arrow for object columns
							if ($scope.columnDefs[i].type == 'object') {
								$scope.columnDefs[i]['disableSortArrow'] = true;
							}
						}
					}
				}

				/** Grouping Custom Header  **/
				$scope.renderGroupHeader = function(colDefs) {
					var lstCategories = [];
					var rendredGroup = [];

					colDefs.filter(function(item) {
						if (item.colDef.category) {
							if (lstCategories.indexOf(item.colDef.category) < 0) {
								lstCategories.push(item.colDef.category);
								if (item.colDef.category !== 'none' && item.colDef.category !== 'options' && $scope.initGroupHeaderNames) {
									var obj = {
										icon : 'fa fa-columns',
										title : item.colDef.category,
										action : function(e) {
												$scope.editVisibilityHeaderGroup(e.target.innerText.trim());
										},
										order : 100,
									};

									$scope.gridOptions.gridMenuCustomItems.push(obj);
								}
							}
						}
					});

					for (var i = 0; i < lstCategories.length; i++) {

						/** Caculate the sum of widths by group name **/
						var sumWidth = colDefs.reduce(function(sum, item) {
							if (item.colDef.category && item.colDef.visible) {
								if (lstCategories[i] == item.colDef.category && item.colDef.category !== 'none') {
									sum += parseInt(item.drawnWidth);
								} else if (lstCategories[i] == 'none' && item.colDef.category == 'none') {
									rendredGroup.push({
										category : "none",
										width : parseInt(item.drawnWidth),
										visible : true
									});
								}
								return sum;
							} else {
								return sum;
							}
						}, 0);

						/** Add the object to array **/
						if (lstCategories[i] !== "none") {
							var obj = {
								"category" : lstCategories[i],
								width : sumWidth,
								visible : true
							};
							rendredGroup.push(obj);
						}
					}

					$scope.initGroupHeaderNames = false
					return rendredGroup;
				}

				/** Show or Hide groupe of header names **/
				$scope.editVisibilityHeaderGroup = function(groupeNames) {
					$scope.gridOptions.columnDefs = $scope.gridOptions.columnDefs.filter(function(item) {
						if (item.category == groupeNames) {
							item.visible = !item.visible ;
						}
						return item;
					});
					$scope.gridApi.core.notifyDataChange(uiGridConstants.dataChange.COLUMN);

					$scope.headerGroupNames = $scope.headerGroupNames.filter(function(item) {
						if (item.category == groupeNames) {
							item.visible = !item.visible ;
						}
						return item;
					});

				};


				/** Calculate nbrs of rows in Column **/
				$scope.calculateNbrRows = function(col) {
					var itemsContent = angular.element("." + col + ".row-col");
					itemsContent.each(function(item) {
						/** Calculate the nbr of rows in col **/
						var height = $(this).height();
						var font_size = $(this).css('font-size');
						var scale = 1.15;
						var line_height = Math.floor(parseInt(font_size) * scale);
						var rows = height / line_height;
						var nbrLines = Math.round(rows);
						/** Element to hide **/
						var element = $(this).parent().next().children();
						/** Hide dots when resize **/
						if (nbrLines <= 3)
							element.css({
								"opacity" : "0"
							});
						else if (nbrLines > 3)
							element.css({
								"opacity" : "1"
							});
					}) ;
				}
				//==========================================================================================================================================
				if ($scope.paginationOptions) {
					if ($scope.paginationOptions.totalItems && $scope.paginationOptions.getPage && $scope.paginationOptions.itemsPerPage) {
						if ($scope.paginationOptions.totalItems <= $scope.paginationOptions.itemsPerPage) {
							$scope.gridOptions.enablePaginationControls = false;
							//---------------------------
							$scope.gridOptions.totalItems = $scope.paginationOptions.totalItems;

							$scope.gridOptions.paginationPageSize = $scope.paginationOptions.totalItems;
							$scope.gridOptions.paginationPageSizes = $scope.paginationOptions.totalItems;
						//---------------------------------------------------
						} else {
							$scope.gridOptions.enablePaginationControls = false ;
							$scope.gridOptions.useExternalPagination = true;
							$scope.gridOptions.totalItems = $scope.paginationOptions.totalItems;

							$scope.gridOptions.paginationPageSize = $scope.paginationOptions.itemsPerPage;
							$scope.gridOptions.paginationPageSizes = $scope.paginationOptions.itemsPerPage;
						}
					} else {
						$scope.gridOptions.enablePaginationControls = false ;
						$scope.gridOptions.paginationPageSize = $scope.paginationOptions.itemsPerPage;
						$scope.gridOptions.paginationPageSizes = $scope.paginationOptions.itemsPerPage;
						//--------------------------------------------------------------------
						//							$scope.gridOptions.totalItems = $scope.data.length; 
						//							if($scope.data.length<$scope.paginationOptions.itemsPerPage){
						//								$scope.totalPages = 1 ;
						//							}else{
						//								
						//								$scope.totalPages = Math.trunc($scope.data.length /$scope.paginationOptions.itemsPerPage)+1 ;
						//							}

					}
				}
				//=======================================================		Options		========================================================
				var colDefsBackUp = angular.copy($scope.columnDefs);
				if ($scope.options) {

					if ($scope.options.add) {
						$scope.gridOptions.appScopeProvider['add'] = $scope.options.add ;
					} else {
						optionsColumn.displayName = ' ';
					}

					//cell template definition
					if ($scope.options.remove || $scope.options.edit || $scope.options.duplicate || $scope.options.display) {
						var optionsColumn = {};
						optionsColumn.name = 'Options';
						optionsColumn.minWidth = "110";
						optionsColumn.headerCellClass = "options-cell";
						optionsColumn.cellClass = "delimiter-lft";
						optionsColumn.category = "options";

						var cellTemplate = '<div class="ui-grid-cell-contents align-items">';
						for (var option in $scope.options) {
							switch (option) {
							case 'remove':
								cellTemplate = cellTemplate + '<button class="btn btn-default btn-action" title="Remove" ng-show="row.entity.id" ng-click="grid.appScope.remove(row.entity)"><i class="fa fa-trash-o" aria-hidden="true"></i></button>';
								$scope.gridOptions.appScopeProvider[option] = $scope.options[option];
								break;
							case 'edit':
								cellTemplate = cellTemplate + '<button class="btn btn-default btn-action" title="Edit" ng-show="row.entity.id"ng-click="grid.appScope.edit(row.entity)"><i class="fa fa-pencil" aria-hidden="true"></i></button>';
								$scope.gridOptions.appScopeProvider[option] = $scope.options[option];
								break;
							case 'duplicate':
								cellTemplate = cellTemplate + '<button class="btn btn-default btn-action" title="Duplicate" ng-show="row.entity.id" ng-click="grid.appScope.duplicate(row.entity)"><i class="fa fa-clone" aria-hidden="true"></i></button>';
								$scope.gridOptions.appScopeProvider[option] = $scope.options[option];
								break;
							case 'display':
								cellTemplate = cellTemplate + '<button class="btn btn-default btn-action" title="Display" ng-show="row.entity.id" ng-click="grid.appScope.display(row.entity)"><i class="fa fa-eye" aria-hidden="true"></i></button>';
								$scope.gridOptions.appScopeProvider[option] = $scope.options[option];
								break;
							}
						}
						cellTemplate = cellTemplate + '</div>';
						optionsColumn.cellTemplate = cellTemplate ;
						if (colDefsBackUp)
							colDefsBackUp.push(optionsColumn);
					}
				}

				// affect columnDefs  and the data of the grid
				$scope.gridOptions.columnDefs = colDefsBackUp;
				$scope.gridOptions.data = $scope.data;
			};

			/***		Initialization 		***/
			$scope.initializeGrid();
			$scope.uiGridConstants = uiGridConstants;

			$scope.isVisible = false;
			$scope.currentGroupping = undefined ;

			$scope.sorter = {
				"column" : null,
				"direction" : null
			};
			$scope.dateFilter = {
				startDate : undefined,
				endDate : undefined
			};
			$scope.numberFilter = {
				min : undefined,
				max : undefined
			};
			$scope.stringFilter = {
				filteredItems : [],
				checkAll : undefined,
				checkboxVals : [],
				searchField : undefined
			};
			$scope.multipleFilter = {
				searchFieldOfListFilter : undefined
			};

			/****	reset grid  ***/
			$scope.resetGrid = function() {	
				var currentPage = $scope.gridOptions.paginationCurrentPage;
				$scope.dateFilter = {
					startDate : undefined,
					endDate : undefined
				};
				$scope.numberFilter = {
					min : undefined,
					max : undefined
				};
				$scope.stringFilter = {
					filteredItems : [],
					checkAll : undefined,
					checkboxVals : [],
					searchField : undefined
				};
				$scope.multipleFilter = {
					searchFieldOfListFilter : undefined
				};
				$scope.unGroup();
				$scope.uiGridConstants = uiGridConstants;
				$scope.isVisible = false;
				$scope.currentGroupping = undefined ;
				$scope.sorter = {
						"column" : null,
						"direction" : null
					     };
				$scope.filtersMap = new Map();
				$scope.gridOptions.data = $scope.data;				
			    angular.forEach($scope.gridOptions.columnDefs, function(item) {
				item.visible = true ;
			     });
	            $scope.gridApi.grid.queueGridRefresh();  
				if ($scope.gridOptions.useExternalPagination == true)
					$scope.gridOptions.paginationCurrentPage = currentPage;
			};

			/***	change date picker with mask***/
			$scope.changeModal = function(date) {
				$scope.activity.introducedDate = date ;
			}

			/***	Update Grid size an footer	***/
			$scope.$watch('gridOptions.data.length', function() {
				$scope.applyGridClass = false;
				if ($scope.gridOptions.data) {
					if ($scope.gridOptions.data.length == 0) {
						$scope.gridOptions.showGridFooter = true;
						$scope.gridHeight = String(35 + 32) + "px";
						$scope.divHeight = "auto";
					} else {
						$scope.gridOptions.showGridFooter = false;
						if ($scope.gridOptions.enablePaginationControls == false) {
							if ($scope.paginationOptions) {

								var dataHeight = $scope.paginationOptions ? 38 * $scope.paginationOptions.itemsPerPage : 38 * $scope.gridOptions.data.length;
								//var dataHeight = 38 * $scope.gridOptions.data.length;
								if ($scope.totalPages == $scope.currentPage && $scope.gridOptions.data.length < $scope.paginationOptions.itemsPerPage) {
									dataHeight = 38 * $scope.gridOptions.data.length;
								}

								var aggregationFooterHeight = $scope.gridOptions.showColumnFooter ? 35 : 0;
								$scope.gridHeight = String(dataHeight + aggregationFooterHeight + 50) + "px";



							} else { //enable PaginationControls null 
								$scope.gridHeight = String(38 * $scope.gridOptions.data.length) + "px";
								$scope.divHeight = String(38 * $scope.gridOptions.data.length + 10) + "px";
							}
						}
					}
				}
			}, true);

			/***	Check the visibility of Dropdown 	****/
			$scope.showMenu = function(col) {
				// to fix th behavior of of filters
				if ($scope.currentCol === col && $scope.isVisible) {
					$scope.isVisible = false ;
					return;
				} else if ($scope.isVisible) {
					$scope.isVisible = false;
				}

				$scope.currentCol = col ;
				$scope.selectedField = col.field ;
				$scope.dataGrid = col.grid.options.data ;

				//	filters initialization
				switch ($scope.currentCol.colDef.type) {
				case "number":
					var filterContent = $scope.filtersMap.get($scope.selectedField);
					if (filterContent) {
						$scope.numberFilter.min = filterContent.min ;
						$scope.numberFilter.max = filterContent.max ;
					}
					break;
				case "date":
					var filterContent = $scope.filtersMap.get($scope.selectedField);
					if (filterContent) {
						$scope.dateFilter.startDate = filterContent.startDate ;
						$scope.dateFilter.endDate = filterContent.endDate;
					}
					break;
				case "object":
					var filterContent = $scope.filtersMap.get($scope.selectedField);
					if (filterContent) {
						$scope.multipleFilter.searchFieldOfListFilter = filterContent.searchParametersAsString ;
					}
					break ;
				case "string":
					$scope.stringFilter.checkboxVals = $scope.checkDuplicateItems($scope.selectedField, $scope.data);
					var filterContent = $scope.filtersMap.get($scope.selectedField);
					
					if (filterContent) {
						var itemsToFilter = filterContent.itemsToFilter;
						for (var i = 0; i < $scope.stringFilter.checkboxVals.length; i++) {
							if (existsInList($scope.stringFilter.checkboxVals[i].name, itemsToFilter))
								$scope.stringFilter.checkboxVals[i].isChecked = true;
						}
						if ($scope.stringFilter.checkboxVals.length == itemsToFilter.length)
							$scope.stringFilter.checkAll = true ;
						else
							$scope.stringFilter.checkAll = false ;

					} else {
						$scope.stringFilter.checkAll = true ;
						$scope.selectAllItems();
					}
					break;
				}
				$scope.isVisible = !$scope.isVisible ;

			};


			/***	check the existence of an element in list	***/
			function existsInList(element, list) {
				for (var i = 0; i < list.length; i++) {
					if (list[i] === element)
						return true;
				}
				return false;
			}
			;

			/***  get value from object by complex key	***/
			getValueFromObjectByKey = function(object, key) {
				var attributs = key.split(".");
				var aux = object;
				for (var i = 0; i < attributs.length; i++) {
					aux = aux[attributs[i]];
					if (!aux) {
						return null;
					}
				}
				return aux;
			};


			/***	Remove the duplicate Item From object 	***/
			$scope.checkDuplicateItems = function(field, valuesField) {
				items = [] ;
				valuesField.forEach(function(element) {
					if (field.indexOf('.') > -1) {
						if (!existsInList(getValueFromObjectByKey(element, field), items) && getValueFromObjectByKey(element, field))
							items.push(getValueFromObjectByKey(element, field)) ;
					} else {
						
						if (!existsInList(element[field], items) && element[field] )
							items.push(element[field]) ;
					}
				})
				result = [];
				if (items.length > 0) {
					items.forEach(function(element) {
						var item = {
							name : $filter('htmlToPlaintext')(element),
							isChecked : false
						};
						result.push(item);
					})
				}
				return result;
			};

			/***	Do the Sort of current column 	***/
			$scope.doSort = function(col) {
				if (col.colDef.type != 'object') {
					if (col == $scope.sorter.column) {
						var dir = $scope.sorter.direction;
						if (dir == null || dir.toUpperCase() == 'DESC') {
							$scope.gridApi.grid.sortColumn(col, $scope.uiGridConstants.ASC, false);
							$scope.sorter.column = col;
							$scope.sorter.direction = "ASC";
						} else {
							$scope.gridApi.grid.sortColumn(col, $scope.uiGridConstants.DESC, false);
							$scope.sorter.column = col;
							$scope.sorter.direction = "DESC";
						}
					} else {
						$scope.gridApi.grid.sortColumn(col, $scope.uiGridConstants.ASC, false);
						$scope.sorter.column = col;
						$scope.sorter.direction = "ASC";
					}
				}
				$scope.gridApi.grid.queueGridRefresh();
			}

			/***	 Check all checkbox in dropdwon ***/
			$scope.selectAllItems = function(searchField) {
				if (searchField)
					$scope.stringFilter.checkAll = true ;
				if ($scope.stringFilter.checkAll) {
					angular.forEach($scope.stringFilter.checkboxVals, function(item) {
						item.isChecked = true ;
					});
				} else {
					angular.forEach($scope.stringFilter.checkboxVals, function(item) {
						item.isChecked = false ;
					});
				}
			};

			/***	 Dropdown List 	***/
			$document.on('click', function(event) {
				var div = document.getElementById($scope.id);
				if (div == null)
					return
				var rect = div.getBoundingClientRect();
				if (event.originalEvent) {

					if (event.originalEvent.srcElement.offsetParent) {
						if (event.target.className == 'fa fa-angle-down' || event.originalEvent.srcElement.offsetParent.className.indexOf('open-date') > -1 || event.originalEvent.srcElement.offsetParent.className.indexOf('menu-list') > -1 || event.originalEvent.srcElement.offsetParent.className.indexOf('uib-day') > -1) {
							if (event.target.className == 'fa fa-angle-down') {
								$scope.leftMenu = String(event.clientX - rect.left - 202 - event.offsetX) + "px";
								$scope.topMenu = String(event.clientY - rect.top - event.offsetY - 10) + "px";
							}
							$scope.$apply();
						} else {
							$scope.isVisible = false;
							$scope.$apply();
						}
					}
				}
			});

			angular.element($window).bind('resize', function() {
				$scope.isVisible = false;
			});

			/***	Key press enter : to filter	*****/
			$document.bind("keypress", function(event) {
				if (event.keyCode == 13 && $scope.isVisible == true) {
					if ($scope.currentCol.colDef.type == 'object')
						$scope.searchInColumnList();
					else if ($scope.currentCol.colDef.type == 'number')
						$scope.searchByNumberRange();
					else if ($scope.currentCol.colDef.type == 'string')
						$scope.searchBySelectedItems();
					else if ($scope.currentCol.colDef.type == 'date')
						$scope.searchByDateRange() ;
					$scope.$apply();
				}
			});

			/***  Group by column   ***/
			$scope.groupByColumn = function() {
				$scope.gridOptions.treeRowHeaderAlwaysVisible = true;
				$timeout(function() {
					$scope.gridApi.grouping.clearGrouping();
					$scope.gridApi.grouping.groupColumn($scope.currentCol.name);
					$scope.isVisible = false ;
					$scope.currentGroupping = $scope.currentCol.name ;
				});
			};

			/***		ungroup		***/
			$scope.unGroup = function() {
				$scope.gridApi.grouping.clearGrouping();
				$scope.gridOptions.treeRowHeaderAlwaysVisible = false;
				$scope.isVisible = false ;
				$scope.currentGroupping = undefined ;
			}
			$(document).ready(function() {
				$('[data-toggle="tooltip"]').tooltip({
					'html' : true
				});
			});

			$scope.cancel = function() {
				$scope.isVisible = false ;
			};

			/**********************************************************************************************************************************************************
			*******************************									FILTERS BEHAVIOUR					*******************************************************
			***********************************************************************************************************************************************************/


			/***		Search in date filter 		***/
			$scope.searchByDateRange = function() {
				isFiltered = true;
				if (!$scope.dateFilter.startDate && !$scope.dateFilter.endDate) {
					$scope.filtersMap.delete($scope.currentCol.field);
					$scope.gridOptions.data = $scope.filterGrid();
					$scope.cleanDateFilterVariables() ;
				} else {
					if ($scope.dateFilter.startDate > $scope.dateFilter.endDate) {
						//						alert("Check the dates you entered");
						$scope.cleanDateFilterVariables();
						return;
					}
					var filterContent = {
						type : "date",
						startDate : undefined,
						endDate : undefined
					};
					if ($scope.dateFilter.startDate)
						filterContent.startDate = $scope.dateFilter.startDate;
					if ($scope.dateFilter.endDate)
						filterContent.endDate = $scope.dateFilter.endDate ;

					$scope.filtersMap.set($scope.currentCol.field, filterContent) ;
					$scope.gridOptions.data = $scope.filterGrid();
					$scope.cleanDateFilterVariables() ;
				}
			};

			$scope.cleanDateFilterVariables = function() {
				$scope.dateFilter.startDate = undefined ;
				$scope.dateFilter.endDate = undefined ;
				$scope.isVisible = false;
			};

			/****	Search in number filter 	****/
			$scope.searchByNumberRange = function() {
				isFiltered = true;
				if (!$scope.numberFilter.min && !$scope.numberFilter.max) {
					$scope.filtersMap.delete($scope.currentCol.field);
					$scope.gridOptions.data = $scope.filterGrid();
					$scope.cleanNumberFilterVariables();
				} else {
					if ($scope.numberFilter.min > $scope.numberFilter.max) {
						alert("Check the numbers you entered");
						$scope.cleanNumberFilterVariables();
						return;
					}
					var filterContent = {
						type : "number",
						min : undefined,
						max : undefined
					};
					if ($scope.numberFilter.min)
						filterContent.min = $scope.numberFilter.min;
					if ($scope.numberFilter.max)
						filterContent.max = $scope.numberFilter.max;

					$scope.filtersMap.set($scope.currentCol.field, filterContent) ;
					$scope.gridOptions.data = $scope.filterGrid();
					$scope.cleanNumberFilterVariables();
				}
			};

			$scope.cleanNumberFilterVariables = function() {
				$scope.numberFilter.min = undefined ;
				$scope.numberFilter.max = undefined ;
				$scope.isVisible = false;
			};

			/*** 	filter by selected items 	****/
			$scope.searchBySelectedItems = function() {
				isFiltered = true;
				var checkedItems = []
				$scope.stringFilter.filteredItems.forEach(function(element) {
					if (element.isChecked)
						checkedItems.push(element.name) ;
				})
            
				if (checkedItems.length == $scope.stringFilter.checkboxVals.length) {
					$scope.filtersMap.delete($scope.currentCol.field);
				} else {
					if(checkedItems.length == 0){
						var checkedItems = [""]
					}
					var filterContent = {
						type : "string",
						itemsToFilter : checkedItems
					}
					$scope.filtersMap.set($scope.currentCol.field, filterContent) ;
				}
				$scope.gridOptions.data = $scope.filterGrid();
				$scope.cleanStringFilterVariables();
			};


			$scope.cleanStringFilterVariables = function() {
				$scope.stringFilter.filteredItems = [];
				$scope.stringFilter.searchField = "" ;
				$scope.stringFilter.checkboxVals = [] ;
				$scope.stringFilter.checkAll = false ;
				$scope.isVisible = false;
			};

			/***		filter when colum contains a list 	***/

			$scope.searchInColumnList = function() {
				isFiltered = true;
				if ($scope.multipleFilter.searchFieldOfListFilter == '' || $scope.multipleFilter.searchFieldOfListFilter == undefined) {
					$scope.filtersMap.delete($scope.currentCol.field);
					$scope.gridOptions.data = $scope.filterGrid();
					$scope.cleanNumberFilterVariables();
				} else {
					var searchParameters = $scope.multipleFilter.searchFieldOfListFilter.split(";"); //<====== separator
					if (searchParameters.length > 0) {
						var filterContent = {
							type : "list",
							searchParameters : searchParameters,
							searchParametersAsString : $scope.multipleFilter.searchFieldOfListFilter
						};
						$scope.filtersMap.set($scope.currentCol.field, filterContent) ;
						$scope.gridOptions.data = $scope.filterGrid();
						$scope.cleanListFilterVariables() ;
					}
				}
			};

			$scope.cleanListFilterVariables = function() {
				$scope.multipleFilter.searchFieldOfListFilter = undefined ;
				$scope.isVisible = false;
			};



			/***	filter function		***/
			$scope.filterGrid = function() {
				if ($scope.filtersMap.size == 0) {
					return $scope.data;
				} else {
					var result = [];
					$scope.data.forEach(function(element) {
						var test;
						for (var key of $scope.filtersMap.keys()) {
							var value = $scope.filtersMap.get(key);
							switch (value.type) {
							case "date":
								if (value.startDate && !value.endDate && value.startDate <= element[key])
									test = true ;
								else if (!value.startDate && value.endDate && element[key] <= value.endDate)
									test = true ;
								else if (value.startDate && value.endDate && value.startDate <= element[key] && element[key] <= value.endDate)
									test = true ;
								else
									test = false ;
								break;
							case "number":
								if (value.min && !value.max && value.min <= element[key])
									test = true ;
								else if (!value.min && value.max && element[key] <= value.max)
									test = true ;
								else if (value.min && value.max && value.min <= element[key] && element[key] <= value.max)
									test = true;
								else
									test = false ;
								break;
							case "string":
								if (key.indexOf('.') > -1) {
									if (existsInList(getValueFromObjectByKey(element, key), value.itemsToFilter))
										test = true;
									else
										test = false ;
								} else {
									if (existsInList(element[key], value.itemsToFilter))
										test = true ;
									else
										test = false ;
								}
								break ;
							case "list":
								if (element[key] == undefined)
									test = false ;
								else if (element[key].length == 0)
									test = false ;else {
									var localTest = true;
									for (var i = 0; i < value.searchParameters.length; i++) {

										var paramterExists = false;
										for (var j = 0; j < element[key].length; j++) {
											if ($scope.gridOptions.appScopeProvider[key](element[key][j]).toLowerCase().indexOf(value.searchParameters[i].toLowerCase()) != -1) {
												paramterExists = true ;
												break ;
											}
										}
										if (paramterExists == false) {
											localTest = false ;
											break;
										}
									}
									test = localTest;
								}
								break;
							}
							if (test == false)
								break ; }
						if (test == true)
							result.push(element) ;
					})
					return result;
				}
			};


			$scope.disableSelectAll = function(item) {
				if (!item.isChecked && $scope.stringFilter.checkAll) {
					$scope.stringFilter.checkAll = false;
				}
			}
			$scope.$watch('data', function() {
				if ($scope.data && $scope.data.length > 0 && !isFiltered) {
					$scope.gridOptions.data = $scope.data;
					isFiltered = false;
				////                    $scope.initializeGrid(); 
				//                    $scope.uiGridConstants = uiGridConstants;
				//                    
				//                    $scope.isVisible = false;	
				//                    $scope.currentGroupping = undefined ; 
				//                    
				//                    $scope.sorter = {
				//                          "column" : null,
				//                          "direction" : null
				//                    };
				//                    $scope.dateFilter = {startDate : undefined,endDate : undefined} ;
				//                    $scope.numberFilter = {min : undefined, max : undefined} ; 
				//                    $scope.stringFilter = {filteredItems:[],checkAll :undefined,checkboxVals:[],searchField:undefined};
				}
			}, true);

		//			$scope.$watch('data', function(){
		//				if($scope.data && $scope.data.length>0){
		//					$scope.gridOptions.data = $scope.data;
		//					$scope.uiGridConstants = uiGridConstants;
		//					
		//			    	$scope.isVisible = false;
		//			    	$scope.currentGroupping = undefined ; 
		//			    	
		//			    	$scope.sorter = {
		//					  	"column" : null,
		//					  	"direction" : null
		//					};
		//					$scope.dateFilter = {startDate : undefined,endDate : undefined} ;
		//					$scope.numberFilter = {min : undefined, max : undefined} ; 
		//					$scope.stringFilter = {filteredItems:[],checkAll :undefined,checkboxVals:[],searchField:undefined};
		//				}
		//			},true);
		}
	}

})