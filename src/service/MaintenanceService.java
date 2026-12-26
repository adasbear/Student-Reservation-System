package service;

import model.Computer;
import model.ComputerStatus;
import model.MaintenanceRequest;
import model.MaintenanceStatus;

import java.io.Serializable;
import java.util.ArrayList;

// Handles broken computer reports and maintenance updates
public class MaintenanceService implements Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<MaintenanceRequest> requests = new ArrayList<>();
    private int nextId = 1;

    // Student reports a computer problem
    public MaintenanceRequest reportIssue(Computer pc, String username, String issue) {
        String id = "MNT-" + nextId;
        nextId++;
        MaintenanceRequest req = new MaintenanceRequest(id, pc.getComputerId(), username, issue.trim());
        requests.add(req);
        pc.setStatus(ComputerStatus.FAILED);
        return req;
    }

    public ArrayList<MaintenanceRequest> getAllRequests() {
        return requests;
    }

    // Return only the requests that are still pending
    public ArrayList<MaintenanceRequest> getPendingRequests() {
        ArrayList<MaintenanceRequest> pending = new ArrayList<>();
        for (MaintenanceRequest req : requests) {
            if (req.getStatus() == MaintenanceStatus.PENDING) {
                pending.add(req);
            }
        }
        return pending;
    }

    public int getPendingCount() {
        int count = 0;
        for (MaintenanceRequest req : requests) {
            if (req.getStatus() == MaintenanceStatus.PENDING) {
                count++;
            }
        }
        return count;
    }

    // Admin updates the status of a maintenance request
    public boolean updateStatus(String requestId, MaintenanceStatus newStatus, LabService labService) {
        for (MaintenanceRequest req : requests) {
            if (req.getRequestId().equalsIgnoreCase(requestId.trim())) {
                req.setStatus(newStatus);
                Computer pc = labService.findById(req.getComputerId());
                if (pc != null) {
                    if (newStatus == MaintenanceStatus.IN_PROGRESS) {
                        pc.setStatus(ComputerStatus.UNDER_MAINTENANCE);
                    } else if (newStatus == MaintenanceStatus.COMPLETED) {
                        pc.setStatus(ComputerStatus.AVAILABLE);
                    }
                }
                return true;
            }
        }
        return false;
    }
}
