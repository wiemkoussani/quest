package com.africinvest.erp.service.impl.ai.reporting;

// No longer needed — entity resolution is now performed by the outline LLM itself,
// which reads entity catalogs injected as context into the system prompt and resolves
// user-provided names against them. Catalog fetching is done deterministically in Java
// (direct tool method calls, no LLM) inside ReportingOutlineServiceImpl.
