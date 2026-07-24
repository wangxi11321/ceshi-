package com.medical.record.dto;

import java.util.List;

public class MedicalRecordExportResponse {
    
    private boolean success;
    private int totalRecords;
    private List<FileInfo> files;
    private String errorMessage;
    
    public MedicalRecordExportResponse() {
    }
    
    public MedicalRecordExportResponse(boolean success, int totalRecords, List<FileInfo> files) {
        this.success = success;
        this.totalRecords = totalRecords;
        this.files = files;
    }
    
    public static MedicalRecordExportResponse success(int totalRecords, List<FileInfo> files) {
        return new MedicalRecordExportResponse(true, totalRecords, files);
    }
    
    public static MedicalRecordExportResponse failure(String errorMessage) {
        MedicalRecordExportResponse response = new MedicalRecordExportResponse();
        response.setSuccess(false);
        response.setErrorMessage(errorMessage);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public List<FileInfo> getFiles() {
        return files;
    }

    public void setFiles(List<FileInfo> files) {
        this.files = files;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public static class FileInfo {
        
        private String fileName;
        private String filePath;
        private int recordCount;
        private String month;
        private String date;
        
        public FileInfo() {
        }
        
        public FileInfo(String fileName, String filePath, int recordCount, String month) {
            this.fileName = fileName;
            this.filePath = filePath;
            this.recordCount = recordCount;
            this.month = month;
        }
        
        public FileInfo(String fileName, String filePath, int recordCount, String month, String date) {
            this.fileName = fileName;
            this.filePath = filePath;
            this.recordCount = recordCount;
            this.month = month;
            this.date = date;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public int getRecordCount() {
            return recordCount;
        }

        public void setRecordCount(int recordCount) {
            this.recordCount = recordCount;
        }

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }
    }
}