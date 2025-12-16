package rw.ac.auca.finalprojectgroupfa.models;


import java.util.Date;
import java.util.Map;

public class SystemAnalytics {
    private int totalUsers;
    private int totalPatients;
    private int totalConsultations;
    private int activeConsultations;
    private int completedConsultations;
    private Map<String, Integer> consultationsByDistrict;
    private Map<String, Integer> usersByRole;
    private Date lastUpdated;
    private int syncQueueSize;
    private int failedSyncs;

    // Getters and setters
    public int getTotalUsers() { return totalUsers; }
    public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }

    public int getTotalPatients() { return totalPatients; }
    public void setTotalPatients(int totalPatients) { this.totalPatients = totalPatients; }

    public int getTotalConsultations() { return totalConsultations; }
    public void setTotalConsultations(int totalConsultations) { this.totalConsultations = totalConsultations; }

    public int getActiveConsultations() { return activeConsultations; }
    public void setActiveConsultations(int activeConsultations) { this.activeConsultations = activeConsultations; }

    public int getCompletedConsultations() { return completedConsultations; }
    public void setCompletedConsultations(int completedConsultations) { this.completedConsultations = completedConsultations; }

    public Map<String, Integer> getConsultationsByDistrict() { return consultationsByDistrict; }
    public void setConsultationsByDistrict(Map<String, Integer> consultationsByDistrict) { this.consultationsByDistrict = consultationsByDistrict; }

    public Map<String, Integer> getUsersByRole() { return usersByRole; }
    public void setUsersByRole(Map<String, Integer> usersByRole) { this.usersByRole = usersByRole; }

    public Date getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Date lastUpdated) { this.lastUpdated = lastUpdated; }

    public int getSyncQueueSize() { return syncQueueSize; }
    public void setSyncQueueSize(int syncQueueSize) { this.syncQueueSize = syncQueueSize; }

    public int getFailedSyncs() { return failedSyncs; }
    public void setFailedSyncs(int failedSyncs) { this.failedSyncs = failedSyncs; }
}