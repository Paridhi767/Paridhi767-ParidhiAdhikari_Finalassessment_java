package gui;

import util.CompetitorList;
import model.PACompetitor;

import java.util.Scanner;

/**
 * Manager class - Console-based competitor report generator.
 * 
 * <p>This class provides console interface for viewing competitor reports.
 * User can enter a Competitor ID to view full/short details.</p>
 * 
 * <p>This can be run standalone or called from GUI.</p>
 * 
 * @author PA
 * @version 1.0
 */
public class Manager {

    /**
     * Runs the console menu for viewing competitor reports.
     */
    public static void runConsoleMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        
        while (running) {
            System.out.println("REPORT MENU");
            System.out.println("1. View Full Details (enter Competitor ID)");
            System.out.println("2. View Short Details (enter Competitor ID)");
            System.out.println("3. View All Competitor Details");
            System.out.println("4. View Statistical Summary");
            System.out.println("5. Exit Console Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter Competitor ID: ");
                    String idInput1 = scanner.nextLine().trim();
                    try {
                        int id = Integer.parseInt(idInput1);
                        PACompetitor comp = CompetitorList.getCompetitor(id);
                        if (comp != null) {
                            System.out.println();
                            CompetitorList.printFullDetails(id);
                        } else {
                            System.out.println("Competitor with ID " + id + " not found.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ID. Please enter a number.");
                    }
                    System.out.println();
                    break;

                case "2":
                    System.out.print("Enter Competitor ID: ");
                    String idInput2 = scanner.nextLine().trim();
                    try {
                        int id = Integer.parseInt(idInput2);
                        PACompetitor comp = CompetitorList.getCompetitor(id);
                        if (comp != null) {
                            System.out.println();
                            CompetitorList.printShortDetails(id);
                        } else {
                            System.out.println("Competitor with ID " + id + " not found.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ID. Please enter a number.");
                    }
                    System.out.println();
                    break;

                case "3":
                    CompetitorList.printAllCompetitorDetails();
                    break;

                case "4":
                    CompetitorList.printStatisticalSummary();
                    break;

                case "5":
                    System.out.println("Exiting console menu...\n");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1-5.\n");
            }
        }
    }

    /**
     * Main method - runs the console menu standalone.
     */
    public static void main(String[] args) {
        runConsoleMenu();
    }
}
