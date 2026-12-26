package model;

import java.io.Serializable;

// Stores a problem report for a broken computer
public class MaintenanceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private String computerId;
    private String reportedBy;
    private String issue;
    private MaintenanceStatus status;

    public MaintenanceRequest(String requestId, String computerId, String reportedBy, String issue) {
        this.requestId = requestId;
        this.computerId = computerId;
        this.reportedBy = reportedBy;
        this.issue = issue;
        this.status = MaintenanceStatus.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getComputerId() {
        return computerId;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public String getIssue() {
        return issue;
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return requestId + " | " + computerId + " | By: " + reportedBy + " | " + status + " | " + issue;
    }
}
