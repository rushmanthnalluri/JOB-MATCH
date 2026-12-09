package db;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;

import models.Application;
import models.Candidate;
import models.Employer;
import models.Job;
import models.Skill;

public final class DatabaseStore {
    private static final String URL_PROPERTY = "jobmatch.db.url";
    private static final String URL_ENV = "JOBMATCH_DB_URL";

    private DatabaseStore() {
    }

    public static boolean isConfigured() {
        String url = rawUrl();
        return url != null && !url.isBlank();
    }

    public static void loadAll(List<Employer> employers, List<Candidate> candidates,
            List<Job> jobs, List<Application> applications, List<Skill> skills) throws SQLException {
        employers.clear();
        candidates.clear();
        jobs.clear();
        applications.clear();
        skills.clear();

        try (Connection connection = connect()) {
            createSchema(connection);
            loadEmployers(connection, employers);
            loadCandidates(connection, candidates);
            loadJobs(connection, jobs);
            loadApplications(connection, applications);
            loadSkills(connection, skills);
        }
    }

    public static void saveAll(List<Employer> employers, List<Candidate> candidates,
            List<Job> jobs, List<Application> applications, List<Skill> skills) throws SQLException {
        try (Connection connection = connect()) {
            createSchema(connection);
            connection.setAutoCommit(false);
            try {
                clearTables(connection);
                saveEmployers(connection, employers);
                saveCandidates(connection, candidates);
                saveJobs(connection, jobs);
                saveSkills(connection, skills);
                saveApplications(connection, applications);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static Connection connect() throws SQLException {
        DbConfig config = DbConfig.from(rawUrl());
        return DriverManager.getConnection(config.jdbcUrl, config.properties);
    }

    private static String rawUrl() {
        String propertyUrl = System.getProperty(URL_PROPERTY);
        if (propertyUrl != null && !propertyUrl.isBlank()) {
            return propertyUrl.trim();
        }
        String envUrl = System.getenv(URL_ENV);
        return envUrl == null ? null : envUrl.trim();
    }

    private static void createSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS employers (
                        id VARCHAR(16) PRIMARY KEY,
                        name TEXT NOT NULL,
                        company TEXT NOT NULL,
                        email TEXT NOT NULL,
                        industry TEXT NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS candidates (
                        id VARCHAR(16) PRIMARY KEY,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        skills TEXT NOT NULL,
                        experience INTEGER NOT NULL,
                        expected_salary INTEGER NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS jobs (
                        id VARCHAR(16) PRIMARY KEY,
                        employer_id VARCHAR(16) NOT NULL REFERENCES employers(id) ON DELETE CASCADE,
                        title TEXT NOT NULL,
                        company TEXT NOT NULL,
                        required_skills TEXT NOT NULL,
                        min_salary INTEGER NOT NULL,
                        max_salary INTEGER NOT NULL,
                        location TEXT NOT NULL,
                        posted_date TEXT NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS skills (
                        id VARCHAR(16) PRIMARY KEY,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        related_skills TEXT NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS applications (
                        candidate_id VARCHAR(16) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
                        job_id VARCHAR(16) NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
                        status TEXT NOT NULL,
                        match_score INTEGER NOT NULL,
                        PRIMARY KEY (candidate_id, job_id)
                    )
                    """);
        }
    }

    private static void clearTables(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM applications");
            statement.executeUpdate("DELETE FROM jobs");
            statement.executeUpdate("DELETE FROM skills");
            statement.executeUpdate("DELETE FROM candidates");
            statement.executeUpdate("DELETE FROM employers");
        }
    }

    private static void loadEmployers(Connection connection, List<Employer> employers) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(
                        "SELECT id, name, company, email, industry FROM employers ORDER BY id")) {
            while (rs.next()) {
                employers.add(new Employer(rs.getString("id"), rs.getString("name"), rs.getString("company"),
                        rs.getString("email"), rs.getString("industry")));
            }
        }
    }

    private static void loadCandidates(Connection connection, List<Candidate> candidates) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(
                        "SELECT id, name, email, skills, experience, expected_salary FROM candidates ORDER BY id")) {
            while (rs.next()) {
                candidates.add(new Candidate(rs.getString("id"), rs.getString("name"), rs.getString("email"),
                        split(rs.getString("skills")), rs.getInt("experience"), rs.getInt("expected_salary")));
            }
        }
    }

    private static void loadJobs(Connection connection, List<Job> jobs) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(
                        "SELECT id, employer_id, title, company, required_skills, min_salary, max_salary, location, posted_date FROM jobs ORDER BY id")) {
            while (rs.next()) {
                jobs.add(new Job(rs.getString("id"), rs.getString("employer_id"), rs.getString("title"),
                        rs.getString("company"), split(rs.getString("required_skills")), rs.getInt("min_salary"),
                        rs.getInt("max_salary"), rs.getString("location"), rs.getString("posted_date")));
            }
        }
    }

    private static void loadApplications(Connection connection, List<Application> applications) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(
                        "SELECT candidate_id, job_id, status, match_score FROM applications ORDER BY candidate_id, job_id")) {
            while (rs.next()) {
                applications.add(new Application(rs.getString("candidate_id"), rs.getString("job_id"),
                        rs.getString("status"), rs.getInt("match_score")));
            }
        }
    }

    private static void loadSkills(Connection connection, List<Skill> skills) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(
                        "SELECT id, name, category, related_skills FROM skills ORDER BY id")) {
            while (rs.next()) {
                skills.add(new Skill(rs.getString("id"), rs.getString("name"), rs.getString("category"),
                        split(rs.getString("related_skills"))));
            }
        }
    }

    private static void saveEmployers(Connection connection, List<Employer> employers) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO employers (id, name, company, email, industry) VALUES (?, ?, ?, ?, ?)")) {
            for (Employer employer : employers) {
                ps.setString(1, employer.id);
                ps.setString(2, employer.name);
                ps.setString(3, employer.company);
                ps.setString(4, employer.email);
                ps.setString(5, employer.industry);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void saveCandidates(Connection connection, List<Candidate> candidates) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO candidates (id, name, email, skills, experience, expected_salary) VALUES (?, ?, ?, ?, ?, ?)")) {
            for (Candidate candidate : candidates) {
                ps.setString(1, candidate.id);
                ps.setString(2, candidate.name);
                ps.setString(3, candidate.email);
                ps.setString(4, String.join(";", candidate.skills));
                ps.setInt(5, candidate.experience);
                ps.setInt(6, candidate.expectedSalary);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void saveJobs(Connection connection, List<Job> jobs) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO jobs (id, employer_id, title, company, required_skills, min_salary, max_salary, location, posted_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (Job job : jobs) {
                ps.setString(1, job.id);
                ps.setString(2, job.employerId);
                ps.setString(3, job.title);
                ps.setString(4, job.company);
                ps.setString(5, String.join(";", job.requiredSkills));
                ps.setInt(6, job.minSalary);
                ps.setInt(7, job.maxSalary);
                ps.setString(8, job.location);
                ps.setString(9, job.postedDate);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void saveSkills(Connection connection, List<Skill> skills) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO skills (id, name, category, related_skills) VALUES (?, ?, ?, ?)")) {
            for (Skill skill : skills) {
                ps.setString(1, skill.id);
                ps.setString(2, skill.name);
                ps.setString(3, skill.category);
                ps.setString(4, String.join(";", skill.related));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void saveApplications(Connection connection, List<Application> applications) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO applications (candidate_id, job_id, status, match_score) VALUES (?, ?, ?, ?)")) {
            for (Application application : applications) {
                ps.setString(1, application.candidateId);
                ps.setString(2, application.jobId);
                ps.setString(3, application.status);
                ps.setInt(4, application.matchScore);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static String[] split(String value) {
        if (value == null || value.isBlank()) {
            return new String[0];
        }
        return value.split(";");
    }

    private static final class DbConfig {
        final String jdbcUrl;
        final Properties properties;

        private DbConfig(String jdbcUrl, Properties properties) {
            this.jdbcUrl = jdbcUrl;
            this.properties = properties;
        }

        static DbConfig from(String rawUrl) {
            if (rawUrl == null || rawUrl.isBlank()) {
                throw new IllegalStateException("Set JOBMATCH_DB_URL before using database storage.");
            }
            if (rawUrl.startsWith("jdbc:postgresql://")) {
                return new DbConfig(normalizeJdbcParameters(rawUrl), new Properties());
            }
            if (!rawUrl.startsWith("postgresql://") && !rawUrl.startsWith("postgres://")) {
                throw new IllegalArgumentException("Database URL must be a PostgreSQL connection string.");
            }

            URI uri = URI.create(rawUrl);
            Properties properties = new Properties();
            String userInfo = uri.getRawUserInfo();
            if (userInfo != null) {
                String[] parts = userInfo.split(":", 2);
                properties.setProperty("user", decode(parts[0]));
                if (parts.length > 1) {
                    properties.setProperty("password", decode(parts[1]));
                }
            }

            StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
            if (uri.getPort() > 0) {
                jdbc.append(':').append(uri.getPort());
            }
            jdbc.append(uri.getRawPath() == null || uri.getRawPath().isBlank() ? "/" : uri.getRawPath());
            if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
                jdbc.append('?').append(normalizeQuery(uri.getRawQuery()));
            }
            return new DbConfig(jdbc.toString(), properties);
        }

        private static String normalizeJdbcParameters(String jdbcUrl) {
            int queryStart = jdbcUrl.indexOf('?');
            if (queryStart < 0) {
                return jdbcUrl;
            }
            return jdbcUrl.substring(0, queryStart + 1) + normalizeQuery(jdbcUrl.substring(queryStart + 1));
        }

        private static String normalizeQuery(String query) {
            return query.replace("channel_binding=", "channelBinding=");
        }

        private static String decode(String value) {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        }
    }
}
