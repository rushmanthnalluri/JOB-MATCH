package models;

public class Application {
    public String candidateId, jobId, status;
    public int matchScore;

    public Application(String candidateId, String jobId, String status, int matchScore) {
        this.candidateId = candidateId; this.jobId = jobId;
        this.status = status; this.matchScore = matchScore;
    }

    @Override public String toString() {
        return String.format("Candidate:%-5s -> Job:%-5s | Status:%-12s | Match: %3d%%",
                candidateId, jobId, status, matchScore);
    }
}
