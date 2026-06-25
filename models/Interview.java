package models;

public class Interview {
    public String id, candidateId, jobId;
    public int startTime, endTime; 

    public Interview(String id, String candidateId, String jobId, int startTime, int endTime) {
        this.id = id; this.candidateId = candidateId; this.jobId = jobId;
        this.startTime = startTime; this.endTime = endTime;
    }

    @Override public String toString() {
        return String.format("[%s] Candidate:%-5s Job:%-5s | %02d:00 - %02d:00",
                id, candidateId, jobId, startTime, endTime);
    }
}
