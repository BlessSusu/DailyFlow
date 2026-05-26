package com.dailyflow.boot.excel;

record ExcelColumnMapping(
        int keywordCol,
        int outputCol,
        int roleCol,
        int reportTypeCol,
        int toneCol,
        int styleCol,
        boolean outputColCreated
) {}
