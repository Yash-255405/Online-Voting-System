package com.OnlineVotingSystem;
import java.io.*;
import java.util.*;

// --- STUDENT MODEL ---
class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    String studentId;
    String password;
    String name;
    String securityQuestion;
    String securityAnswer;

    public Student(String studentId, String password, String name, String securityQuestion, String securityAnswer) {
        this.studentId = studentId;
        this.password = password;
        this.name = name;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
    }
}

// --- CANDIDATE MODEL ---
class Candidate implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String name;
    String party;
    int voteCount;

    public Candidate(int id, String name, String party) {
        this.id = id;
        this.name = name;
        this.party = party;
        this.voteCount = 0;
    }
}

// --- VOTE MODEL ---
class Vote implements Serializable {
    private static final long serialVersionUID = 1L;
    String studentId;
    int candidateId;
    Date timestamp;

    public Vote(String studentId, int candidateId) {
        this.studentId = studentId;
        this.candidateId = candidateId;
        this.timestamp = new Date();
    }
}

public class OnlineVotingSystem {
    // --- DATA STRUCTURES ---
    private static HashMap<String, Student> students = new HashMap<>();
    private static HashMap<Integer, Candidate> candidates = new HashMap<>();
    private static HashMap<String, Boolean> votingStatus = new HashMap<>();
    private static ArrayList<Vote> voteHistory = new ArrayList<>();

    private static final String DATA_FILE = "election_data.ser";
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadData(); // Load previous records on startup

        while (true) {
            System.out.println("\n=== ONLINE VOTING SYSTEM ===");
            System.out.println("1. Student Module");
            System.out.println("2. Admin Module");
            System.out.println("3. Exit & Save");
            System.out.print("Choose an option: ");
            
            int choice = getIntInput();
            
            switch (choice) {
                case 1:
                    studentMenu();
                    break;
                case 2:
                    adminMenu();
                    break;
                case 3:
                    saveData();
                    System.out.println("Data saved successfully. Exiting...");
                    System.exit(0);
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ==========================================
    //            STUDENT MODULE
    // ==========================================
    private static void studentMenu() {
        System.out.println("\n--- Student Module ---");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Forgot Password");
        System.out.print("Select: ");
        int choice = getIntInput();

        if (choice == 1) {
            System.out.print("Enter Student ID: ");
            String id = scanner.nextLine();
            if (students.containsKey(id)) {
                System.out.println("Student ID already registered!");
                return;
            }
            
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Password (min 6 chars): ");
            String pass = scanner.nextLine();
            
            if (pass.length() < 6) {
                System.out.println("Password validation failed: Must be at least 6 characters.");
                return;
            }

            System.out.print("Security Question (e.g., First pet's name?): ");
            String sq = scanner.nextLine();
            System.out.print("Security Answer: ");
            String sa = scanner.nextLine();

            students.put(id, new Student(id, pass, name, sq, sa));
            votingStatus.put(id, false); 
            System.out.println("Registration Successful!");

        } else if (choice == 2) {
            System.out.print("Enter Student ID: ");
            String id = scanner.nextLine();
            System.out.print("Enter Password: ");
            String pass = scanner.nextLine();

            Student s = students.get(id);
            if (s != null && s.password.equals(pass)) {
                studentDashboard(s);
            } else {
                System.out.println("Invalid Credentials.");
            }
        } else if (choice == 3) {
            System.out.print("Enter Student ID: ");
            String id = scanner.nextLine();
            Student s = students.get(id);
            if (s != null) {
                System.out.println("Security Question: " + s.securityQuestion);
                System.out.print("Answer: ");
                String ans = scanner.nextLine();
                if (s.securityAnswer.equalsIgnoreCase(ans)) {
                    System.out.print("Enter New Password: ");
                    s.password = scanner.nextLine();
                    System.out.println("Password updated successfully.");
                } else {
                    System.out.println("Incorrect Answer.");
                }
            } else {
                System.out.println("User not found.");
            }
        }
    }

    private static void studentDashboard(Student s) {
        while (true) {
            System.out.println("\nWelcome, " + s.name);
            System.out.println("1. View Profile");
            System.out.println("2. Cast Vote");
            System.out.println("3. View Voting Status");
            System.out.println("4. Logout");
            System.out.print("Select: ");
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    System.out.println("ID: " + s.studentId + " | Name: " + s.name);
                    break;
                case 2:
                    castVote(s.studentId);
                    break;
                case 3:
                    boolean hasVoted = votingStatus.getOrDefault(s.studentId, false);
                    System.out.println("Voting Status: " + (hasVoted ? "Voted" : "Not Voted Yet"));
                    break;
                case 4:
                    return; 
            }
        }
    }

    private static void castVote(String studentId) {
        if (votingStatus.getOrDefault(studentId, false)) {
            System.out.println("Error: You have already cast your vote! Duplicate voting is prevented.");
            return;
        }

        if (candidates.isEmpty()) {
            System.out.println("No candidates available for voting right now.");
            return;
        }

        displayCandidates();
        System.out.print("Enter Candidate ID to vote for: ");
        int cid = getIntInput();

        if (candidates.containsKey(cid)) {
            candidates.get(cid).voteCount++;
            votingStatus.put(studentId, true);
            voteHistory.add(new Vote(studentId, cid));
            System.out.println("Vote cast successfully!");
        } else {
            System.out.println("Invalid Candidate ID.");
        }
    }

    // ==========================================
    //            ADMIN MODULE
    // ==========================================
    private static void adminMenu() {
        System.out.print("Enter Admin Password (default is 'admin123'): ");
        String pass = scanner.nextLine();
        if (!pass.equals("admin123")) {
            System.out.println("Access Denied.");
            return;
        }

        while (true) {
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1. Add Candidate");
            System.out.println("2. Remove Candidate");
            System.out.println("3. Display Candidate List");
            System.out.println("4. View Total Votes");
            System.out.println("5. Display Winner & Runner-Up");
            System.out.println("6. Export Results to Text File"); // NEW FILE I/O OPTION
            System.out.println("7. Logout");
            System.out.print("Select: ");
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    System.out.print("Enter Candidate ID: ");
                    int id = getIntInput();
                    System.out.print("Enter Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Party: ");
                    String party = scanner.nextLine();
                    candidates.put(id, new Candidate(id, name, party));
                    System.out.println("Candidate Added.");
                    break;
                case 2:
                    System.out.print("Enter Candidate ID to remove: ");
                    int rid = getIntInput();
                    if (candidates.remove(rid) != null) {
                        System.out.println("Candidate Removed.");
                    } else {
                        System.out.println("Candidate not found.");
                    }
                    break;
                case 3:
                    displayCandidates();
                    break;
                case 4:
                    System.out.println("Total Votes Cast: " + voteHistory.size());
                    break;
                case 5:
                    displayResults();
                    break;
                case 6:
                    exportResultsToTextFile(); // CALLS THE NEW METHOD
                    break;
                case 7:
                    return;
            }
        }
    }

    private static void displayCandidates() {
        System.out.println("\n--- Candidate List ---");
        for (Candidate c : candidates.values()) {
            System.out.println("ID: " + c.id + " | Name: " + c.name + " | Party: " + c.party + " | Votes: " + c.voteCount);
        }
    }

    private static void displayResults() {
        if (candidates.isEmpty()) {
            System.out.println("No candidates registered.");
            return;
        }

        List<Candidate> list = new ArrayList<>(candidates.values());
        list.sort((c1, c2) -> Integer.compare(c2.voteCount, c1.voteCount)); 

        System.out.println("\n WINNER: " + list.get(0).name + " (" + list.get(0).party + ") with " + list.get(0).voteCount + " votes!");
        
        if (list.size() > 1) {
            System.out.println(" RUNNER-UP: " + list.get(1).name + " (" + list.get(1).party + ") with " + list.get(1).voteCount + " votes.");
        }
    }

    // ==========================================
    //            FILE I/O & UTILS
    // ==========================================
    
    // NEW METHOD TO EXPORT TEXT FILE
    private static void exportResultsToTextFile() {
        try (FileWriter writer = new FileWriter("Election_Results.txt")) {
            writer.write("==================================\n");
            writer.write("       FINAL ELECTION RESULTS     \n");
            writer.write("==================================\n\n");
            
            writer.write("Total Votes Cast: " + voteHistory.size() + "\n\n");
            
            writer.write("--- Candidate Standings ---\n");
            for (Candidate c : candidates.values()) {
                writer.write("Candidate ID: " + c.id + "\n");
                writer.write("Name: " + c.name + " (" + c.party + ")\n");
                writer.write("Total Votes: " + c.voteCount + "\n");
                writer.write("---------------------------\n");
            }
            
            System.out.println("\n Success! The election results have been saved to 'Election_Results.txt'.");
            System.out.println("To see it in Eclipse, right-click your 'OnlineVotingSystem' folder on the left and click 'Refresh'.");
            
        } catch (IOException e) {
            System.out.println("An error occurred while saving the file: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            students = (HashMap<String, Student>) ois.readObject();
            candidates = (HashMap<Integer, Candidate>) ois.readObject();
            votingStatus = (HashMap<String, Boolean>) ois.readObject();
            voteHistory = (ArrayList<Vote>) ois.readObject();
            System.out.println("Previous election records loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("No previous records found. Starting fresh.");
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(students);
            oos.writeObject(candidates);
            oos.writeObject(votingStatus);
            oos.writeObject(voteHistory);
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static int getIntInput() {
        try {
            int val = scanner.nextInt();
            scanner.nextLine(); 
            return val;
        } catch (InputMismatchException e) {
            scanner.nextLine(); 
            return -1;
        }
    }
}