package model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit Test Class for PACompetitor
 * Tests the competitor model including weighted average calculation.
 * 
 * @author PA
 * @version 1.0
 */
public class PACompetitorTest {
    
    private PACompetitor competitor;
    
    @Before
    public void setUp() {
        competitor = new PACompetitor(200, "Alice", "Green", "alice@email.com", "pass123", "Beginner");
    }
    
    // ==================== Constructor Tests ====================
    
    @Test
    public void testCompetitorCreation() {
        assertNotNull("Competitor should be created", competitor);
    }
    
    @Test
    public void testCompetitorID() {
        assertEquals(200, competitor.getCompetitorID());
    }
    
    @Test
    public void testCompetitorName() {
        assertEquals("Alice", competitor.getFirstName());
        assertEquals("Green", competitor.getLastName());
        assertEquals("Alice Green", competitor.getFullName());
    }
    
    @Test
    public void testCompetitorLevel() {
        assertEquals("Beginner", competitor.getLevel());
    }
    
    @Test
    public void testCompetitorEmail() {
        assertEquals("alice@email.com", competitor.getEmail());
    }
    
    @Test
    public void testCompetitorRole() {
        assertEquals("Player", competitor.getRole());
    }
    
    // ==================== Name Class Tests ====================
    
    @Test
    public void testNameClass() {
        Name name = competitor.getName();
        assertNotNull(name);
        assertEquals("Alice", name.getFirstName());
        assertEquals("Green", name.getLastName());
    }
    
    @Test
    public void testGetInitials() {
        assertEquals("AG", competitor.getInitials());
    }
    
    // ==================== Score Array Tests ====================
    
    @Test
    public void testGetScoreArrayReturnsIntArray() {
        int[] scores = competitor.getScoreArray();
        assertNotNull(scores);
        assertEquals(5, scores.length);
    }
    
    @Test
    public void testInitialScoresEmpty() {
        assertEquals(0, competitor.getRoundsPlayed());
    }
    
    @Test
    public void testAddScore() {
        competitor.addScore(4);
        assertEquals(1, competitor.getRoundsPlayed());
        assertEquals(4, competitor.getScoreArray()[0]);
    }
    
    @Test
    public void testAddMultipleScores() {
        competitor.addScore(4);
        competitor.addScore(3);
        competitor.addScore(5);
        assertEquals(3, competitor.getRoundsPlayed());
    }
    
    @Test
    public void testSetScores() {
        competitor.setScores(4, 3, 5, 2, 4, 5);
        assertEquals(5, competitor.getRoundsPlayed());
        assertEquals(4, competitor.getScoreArray()[0]);
        assertEquals(3, competitor.getScoreArray()[1]);
        assertEquals(5, competitor.getScoreArray()[2]);
        assertEquals(2, competitor.getScoreArray()[3]);
        assertEquals(4, competitor.getScoreArray()[4]);
    }
    
    // ==================== Weighted Average Tests ====================
    
    @Test
    public void testOverallScoreWithNoScores() {
        assertEquals(0.0, competitor.getOverallScore(), 0.01);
    }
    
    @Test
    public void testOverallScoreWithOneScore() {
        competitor.addScore(5);
        // Weighted avg = (5 * 1) / 1 = 5.0
        assertEquals(5.0, competitor.getOverallScore(), 0.01);
    }
    
    @Test
    public void testOverallScoreWithTwoScores() {
        competitor.addScore(4);
        competitor.addScore(6);
        // Weighted avg = (4*1 + 6*2) / (1+2) = 16/3 = 5.33
        assertEquals(5.3, competitor.getOverallScore(), 0.1);
    }
    
    @Test
    public void testOverallScoreAssignmentExample() {
        // Alice Green: 4, 3, 5, 2, 4 (from assignment)
        competitor.setScores(4, 3, 5, 2, 4, 5);
        // Weighted avg = (4*1 + 3*2 + 5*3 + 2*4 + 4*5) / 15
        //              = (4 + 6 + 15 + 8 + 20) / 15 = 53/15 = 3.53
        assertEquals(3.5, competitor.getOverallScore(), 0.1);
    }
    
    @Test
    public void testOverallScoreBobBrown() {
        // Bob Brown: 3, 4, 4, 5, 4
        PACompetitor bob = new PACompetitor(201, "Bob", "Brown", "bob@email.com", "pass", "Intermediate");
        bob.setScores(3, 4, 4, 5, 4, 5);
        // Weighted avg = (3*1 + 4*2 + 4*3 + 5*4 + 4*5) / 15 = 63/15 = 4.2
        assertEquals(4.2, bob.getOverallScore(), 0.1);
    }
    
    @Test
    public void testOverallScoreCarolWhite() {
        // Carol White: 5, 5, 4, 4, 5
        PACompetitor carol = new PACompetitor(202, "Carol", "White", "carol@email.com", "pass", "Advanced");
        carol.setScores(5, 5, 4, 4, 5, 5);
        // Weighted avg = (5*1 + 5*2 + 4*3 + 4*4 + 5*5) / 15 = 68/15 = 4.53
        assertEquals(4.5, carol.getOverallScore(), 0.1);
    }
    
    @Test
    public void testOverallScoreDavidBlack() {
        // David Black: 4, 4, 5, 5, 4
        PACompetitor david = new PACompetitor(203, "David", "Black", "david@email.com", "pass", "Advanced");
        david.setScores(4, 4, 5, 5, 4, 5);
        // Weighted avg = (4*1 + 4*2 + 5*3 + 5*4 + 4*5) / 15 = 67/15 = 4.47
        assertEquals(4.5, david.getOverallScore(), 0.1);
    }
    
    @Test
    public void testOverallScoreAllSameValues() {
        competitor.setScores(5, 5, 5, 5, 5, 5);
        assertEquals(5.0, competitor.getOverallScore(), 0.01);
    }
    
    @Test
    public void testOverallScoreImprovingPattern() {
        competitor.setScores(2, 4, 6, 7, 8, 5);
        // Weighted avg = (2*1 + 4*2 + 6*3 + 7*4 + 8*5) / 15 = 96/15 = 6.4
        assertEquals(6.4, competitor.getOverallScore(), 0.1);
    }
    
    @Test
    public void testOverallScoreDecliningPattern() {
        competitor.setScores(8, 7, 6, 4, 2, 5);
        // Weighted avg = (8*1 + 7*2 + 6*3 + 4*4 + 2*5) / 15 = 66/15 = 4.4
        assertEquals(4.4, competitor.getOverallScore(), 0.1);
    }
    
    // ==================== getFullDetails Tests ====================
    
    @Test
    public void testGetFullDetailsFormat() {
        competitor.setScores(4, 3, 5, 2, 4, 5);
        String details = competitor.getFullDetails();
        
        assertTrue(details.contains("CompetitorID 200"));
        assertTrue(details.contains("Alice Green"));
        assertTrue(details.contains("Beginner"));
        assertTrue(details.contains("4, 3, 5, 2, 4"));
        assertTrue(details.contains("overall score"));
    }
    
    @Test
    public void testGetFullDetailsNoScores() {
        String details = competitor.getFullDetails();
        assertTrue(details.contains("No scores yet"));
    }
    
    // ==================== getShortDetails Tests ====================
    
    @Test
    public void testGetShortDetailsFormat() {
        competitor.setScores(4, 3, 5, 2, 4, 5);
        String details = competitor.getShortDetails();
        
        assertTrue(details.contains("CN 200"));
        assertTrue(details.contains("(AG)"));
        assertTrue(details.contains("overall score"));
    }
    
    // ==================== Level Tests ====================
    
    @Test
    public void testSetLevelIntermediate() {
        competitor.setLevel("Intermediate");
        assertEquals("Intermediate", competitor.getLevel());
    }
    
    @Test
    public void testSetLevelAdvanced() {
        competitor.setLevel("Advanced");
        assertEquals("Advanced", competitor.getLevel());
    }
    
    // ==================== Maximum Rounds Test ====================
    
    @Test
    public void testMaxFiveRounds() {
        competitor.addScore(1);
        competitor.addScore(2);
        competitor.addScore(3);
        competitor.addScore(4);
        competitor.addScore(5);
        competitor.addScore(6); // This should not be added
        
        assertEquals(5, competitor.getRoundsPlayed());
        assertEquals(5, competitor.getScoreArray()[4]);
    }
    
    // ==================== Main method to run tests ====================
    
    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main("model.PACompetitorTest");
    }
}
