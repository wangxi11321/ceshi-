package com.medical.record.dto;

import java.io.Serializable;
import java.util.List;

public class ExamResultStructure implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<ExamProject> ExamResults;

    public static class ExamProject implements Serializable {
        private static final long serialVersionUID = 1L;

        private String approveDate;
        private String projectName;
        private List<ExamItem> examItems;

        public String getApproveDate() { return approveDate; }
        public void setApproveDate(String approveDate) { this.approveDate = approveDate; }
        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }
        public List<ExamItem> getExamItems() { return examItems; }
        public void setExamItems(List<ExamItem> examItems) { this.examItems = examItems; }
    }

    public static class ExamItem implements Serializable {
        private static final long serialVersionUID = 1L;

        private String itemCName;
        private String itemEName;
        private String itemUnit;
        private String examResult;
        private String referPrint;
        private String valueFlag;

        public String getItemCName() { return itemCName; }
        public void setItemCName(String itemCName) { this.itemCName = itemCName; }
        public String getItemEName() { return itemEName; }
        public void setItemEName(String itemEName) { this.itemEName = itemEName; }
        public String getItemUnit() { return itemUnit; }
        public void setItemUnit(String itemUnit) { this.itemUnit = itemUnit; }
        public String getExamResult() { return examResult; }
        public void setExamResult(String examResult) { this.examResult = examResult; }
        public String getReferPrint() { return referPrint; }
        public void setReferPrint(String referPrint) { this.referPrint = referPrint; }
        public String getValueFlag() { return valueFlag; }
        public void setValueFlag(String valueFlag) { this.valueFlag = valueFlag; }
    }

    public List<ExamProject> getExamResults() { return ExamResults; }
    public void setExamResults(List<ExamProject> examResults) { ExamResults = examResults; }
}