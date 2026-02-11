package model;

/**
 * Represents a competitor in the quiz competition.
 * Named using initials (PA) as per assignment requirement.
 * 
 * <p>Uses Name class for competitor name as required by specification.</p>
 * <p>Extra attribute: email (used for login authentication).</p>
 * <p>Overall score calculated using weighted average method.</p>
 * 
 * @author PA
 * @version 1.0
 */
public class PACompetitor {
    private int competitorID;
    private Name name;
    private String level;
    private String email;      // Extra attribute
    private String password;
    private int[] scores;
    private int roundsPlayed;

    /**
     * Constructs a PACompetitor with all required attributes.
     * @param competitorID unique identifier
     * @param firstName first name
     * @param lastName last name
     * @param email email address (extra attribute)
     * @param password password for authentication
     * @param level competition level (Beginner/Intermediate/Advanced)
     */
    public PACompetitor(int competitorID, String firstName, String lastName, 
                        String email, String password, String level) {
        this.competitorID = competitorID;
        this.name = new Name(firstName, lastName);
        this.email = email;
        this.password = password;
        this.level = level;
        this.scores = new int[5];
        this.roundsPlayed = 0;
    }

    // Getters and Setters
    public int getCompetitorID() { return competitorID; }
    public void setCompetitorID(int competitorID) { this.competitorID = competitorID; }

    public int getUserID() { return competitorID; }
    public void setUserID(int id) { this.competitorID = id; }

    public Name getName() { return name; }
    public void setName(Name name) { this.name = name; }

    public String getFirstName() { return name.getFirstName(); }
    public String getLastName() { return name.getLastName(); }
    public String getFullName() { return name.getFullName(); }
    public String getInitials() { return name.getInitials(); }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return "Player"; }

    public int getRoundsPlayed() { return roundsPlayed; }

    /**
     * Returns the array of integer scores.
     * Required by assignment specification.
     * @return int array of 5 scores
     */
    public int[] getScoreArray() {
        return scores;
    }

    /**
     * Adds a score to the next available round.
     * Maximum 5 rounds allowed.
     * @param score the score to add
     */
    public void addScore(int score) {
        if (roundsPlayed < 5) {
            scores[roundsPlayed] = score;
            roundsPlayed++;
        }
    }

    /**
     * Sets all scores at once from database values.
     * @param s1 score for round 1
     * @param s2 score for round 2
     * @param s3 score for round 3
     * @param s4 score for round 4
     * @param s5 score for round 5
     * @param rounds number of rounds played
     */
    public void setScores(int s1, int s2, int s3, int s4, int s5, int rounds) {
        scores[0] = s1;
        scores[1] = s2;
        scores[2] = s3;
        scores[3] = s4;
        scores[4] = s5;
        this.roundsPlayed = rounds;
    }

    /**
     * Calculate overall score using weighted average method.
     * Weight: Round 1 = 1, Round 2 = 2, Round 3 = 3, Round 4 = 4, Round 5 = 5
     * Later rounds have more weight to reward improvement over time.
     * 
     * Formula: (Score1×1 + Score2×2 + Score3×3 + Score4×4 + Score5×5) / (1+2+3+4+5)
     * 
     * @return the weighted average overall score rounded to 1 decimal place
     */
    public double getOverallScore() {
        if (roundsPlayed == 0) return 0.0;

        double weightedSum = 0;
        int totalWeight = 0;

        for (int i = 0; i < roundsPlayed; i++) {
            int weight = i + 1;
            weightedSum += scores[i] * weight;
            totalWeight += weight;
        }

        return Math.round(weightedSum / totalWeight * 10.0) / 10.0;
    }

    /**
     * Returns full details of the competitor including all attributes.
     * Format: CompetitorID X, name Y. Y is a [Level] and received these scores: a, b, c.
     * This gives them an overall score of Z.
     * @return formatted full details string
     */
    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("CompetitorID ").append(competitorID)
          .append(", name ").append(name.getFullName()).append(". ");
        sb.append(name.getFirstName()).append(" is a ").append(level)
          .append(" and received these scores: ");

        if (roundsPlayed == 0) {
            sb.append("No scores yet.");
        } else {
            for (int i = 0; i < roundsPlayed; i++) {
                sb.append(scores[i]);
                if (i < roundsPlayed - 1) sb.append(", ");
            }
            sb.append(".\nThis gives them an overall score of ")
              .append(getOverallScore()).append(".");
        }
        return sb.toString();
    }

    /**
     * Returns short details: competitor number, initials, and overall score.
     * Format: CN X (AB) has overall score Y.
     * @return formatted short details string
     */
    public String getShortDetails() {
        return "CN " + competitorID + " (" + name.getInitials() + 
               ") has overall score " + getOverallScore() + ".";
    }

    @Override
    public String toString() {
        return "PACompetitor{ID=" + competitorID + 
               ", name=" + name.getFullName() + 
               ", level=" + level + 
               ", overall=" + getOverallScore() + "}";
    }
}
