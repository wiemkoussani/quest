update OverviewFields
set relatedFieldSetEnum=9
where visibilityKey in
      ("dealCompanyDashboard.descriptionApprovedTransaction", "dealCompanyDashboard.impactThesis",
       "dealCompanyDashboard.KPIs");
