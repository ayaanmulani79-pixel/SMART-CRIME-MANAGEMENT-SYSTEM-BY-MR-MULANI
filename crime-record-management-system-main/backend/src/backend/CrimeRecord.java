package backend;

/**
 * CrimeRecord model class representing a crime record in the system.
 */
public class CrimeRecord {
    private int id;
    private String firNumber;
    private String crimeType;
    private String description;
    private String victimName;
    private String victimContact;
    private String suspectName;
    private String suspectDescription;
    private String location;
    private String crimeDate;
    private String status;
    private String severity;
    private String officerName;
    private String reportedBy;
    private String createdAt;
    private String updatedAt;

    public CrimeRecord() {}

    public CrimeRecord(String firNumber, String crimeType, String description, String victimName,
                       String victimContact, String suspectName, String suspectDescription,
                       String location, String crimeDate, String status, String severity,
                       String officerName, String reportedBy) {
        this.firNumber = firNumber;
        this.crimeType = crimeType;
        this.description = description;
        this.victimName = victimName;
        this.victimContact = victimContact;
        this.suspectName = suspectName;
        this.suspectDescription = suspectDescription;
        this.location = location;
        this.crimeDate = crimeDate;
        this.status = status;
        this.severity = severity;
        this.officerName = officerName;
        this.reportedBy = reportedBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirNumber() { return firNumber; }
    public void setFirNumber(String firNumber) { this.firNumber = firNumber; }

    public String getCrimeType() { return crimeType; }
    public void setCrimeType(String crimeType) { this.crimeType = crimeType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVictimName() { return victimName; }
    public void setVictimName(String victimName) { this.victimName = victimName; }

    public String getVictimContact() { return victimContact; }
    public void setVictimContact(String victimContact) { this.victimContact = victimContact; }

    public String getSuspectName() { return suspectName; }
    public void setSuspectName(String suspectName) { this.suspectName = suspectName; }

    public String getSuspectDescription() { return suspectDescription; }
    public void setSuspectDescription(String suspectDescription) { this.suspectDescription = suspectDescription; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCrimeDate() { return crimeDate; }
    public void setCrimeDate(String crimeDate) { this.crimeDate = crimeDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getOfficerName() { return officerName; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }

    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "CrimeRecord{id=" + id + ", fir='" + firNumber + "', type='" + crimeType + "', status='" + status + "'}";
    }
}
