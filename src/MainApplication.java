import java.io.*;
import java.util.*;

public class MainApplication {
    private static final List<Forest> availableForests = new ArrayList<>();
    private static Forest currentForest;
    private static Scanner scanner = new Scanner(System.in);
    private static int currentForestIndex = 0;

    // Entry point for the forestry simulation application
    public static void main(String[] args) {
        System.out.println("Welcome to the Forestry Simulation");
        System.out.println("----------------------------------");

        if (args.length == 0) {
            System.out.println("No forests provided.");
            return;
        }

        loadForests(args);

        if (!availableForests.isEmpty()) {
            currentForest = availableForests.get(currentForestIndex);
            runSimulation();
        } else {
            System.out.println("No valid forests to simulate.");
            return;
        }
    }

    // Main simulation loop with menu options
    private static void runSimulation() {
        String input;
        do {
            System.out.print("(P)rint, (A)dd, (C)ut, (G)row, (R)eap, (S)ave, (L)oad, (N)ext, e(X)it: ");
            input = scanner.nextLine().trim().toLowerCase();
            switch (input) {
                case "p":
                    currentForest.printForest();
                    break;
                case "a":
                    currentForest.addTree(currentForest.generateRandomTree());
                    break;
                case "c":
                    cutTree();
                    break;
                case "g":
                    currentForest.simulateGrowth();
                    break;
                case "r":
                    reapTrees();
                    break;
                case "s":
                    saveCurrentForest();
                    break;
                case "l":
                    loadForest();
                    break;
                case "n":
                    nextForest();
                    break;
                case "x":
                    System.out.println("Exiting the Forestry Simulation");
                    break;
                default:
                    System.out.println("Invalid menu option, try again.");
                    break;
            }
        } while (!input.equals("x"));
        scanner.close();
    }

    // Loads forests specified in the program arguments
    private static void loadForests(String[] args) {
        for (String forestName : args) {
            availableForests.add(new Forest(forestName));
        }
        // Initialize the first forest that has a CSV
        for (Forest forest : availableForests) {
            File csvFile = new File(forest.getName() + ".csv");
            if (csvFile.exists()) {
                try {
                    forest.loadTreesFromCSV(forest.getName() + ".csv");
                    currentForest = forest;
                    System.out.println("Initializing from " + currentForest.getName());
                    break;
                } catch (IOException e) {
                    System.out.println("Error loading CSV file for forest " + forest.getName() + ": " + e.getMessage());
                }
            }
        }
    }

    // Prompts user to input a tree index and removes the specified tree if valid
    private static void cutTree() {
        System.out.print("Tree number to cut down: ");
        while (!scanner.hasNextInt()) {
            System.out.println("That is not an integer.");
            scanner.next(); // Consume the non-integer input
            System.out.print("Tree number to cut down: ");
        }
        int index = scanner.nextInt();
        scanner.nextLine();  // Consume the newline left-over
        if (index >= 0 && index < currentForest.getTrees().size()) {
            currentForest.cutDownTree(index);
        } else {
            System.out.println("Tree number " + index + " does not exist.");
        }
    }

    // Prompts user to input a maximum height and replaces trees taller than this height
    private static void reapTrees() {
        System.out.print("Height to reap from: ");
        while (!scanner.hasNextDouble()) {
            System.out.println("That is not an integer.");
            scanner.next(); // Consume the non-double input
            System.out.print("Height to reap from: ");
        }
        double height = scanner.nextDouble();
        scanner.nextLine();  // Consume the newline left-over
        currentForest.reapTrees(height);
    }

    // Saves the current forest state to a file
    private static void saveCurrentForest() {
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos = new FileOutputStream(currentForest.getName() + ".db");
            oos = new ObjectOutputStream(fos);
            oos.writeObject(currentForest);
            System.out.println("Forest saved.");
        } catch (IOException e) {
            System.out.println("Error saving forest: " + e.getMessage());
        } finally {
            if (oos != null) {
                try {
                    oos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Loads a forest state from a file based on user input
    private static void loadForest() {
        System.out.print("Enter forest name: ");
        String name = scanner.nextLine().trim();
        String filename = name + ".db";

        try (FileInputStream fis = new FileInputStream(filename);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            Forest forest = (Forest) ois.readObject();
            availableForests.add(forest);
            currentForest = forest;
        } catch (FileNotFoundException e) {
            System.out.println("Error opening/reading " + filename);
            System.out.println("Old Forest Retained");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading from file " + filename + ": " + e.getMessage());
        }
    }

    // Advances to the next forest in the list and attempts to load its CSV data
    private static void nextForest() {
        if (availableForests.isEmpty()) {
            System.out.println("No forests available.");
            return;
        }

        int originalIndex = currentForestIndex;
        boolean foundValidForest = false;

        do {
            currentForestIndex = (currentForestIndex + 1) % availableForests.size();
            currentForest = availableForests.get(currentForestIndex);
            File csvFile = new File(currentForest.getName() + ".csv");

            if (!csvFile.exists()) {
                System.out.println("Moving to the next forest");
                System.out.println("Initializing from " + currentForest.getName());
                System.out.println("Error opening/reading " + csvFile.getName());
            } else {
                try {
                    currentForest.loadTreesFromCSV(csvFile.getName());
                    System.out.println("Initializing from " + currentForest.getName());
                    foundValidForest = true;
                } catch (IOException e) {
                    System.err.println("Error loading forest: " + e.getMessage());
                }
            }
        } while (!foundValidForest && currentForestIndex != originalIndex);

        if (!foundValidForest) {
            System.out.println("No more forests to initialize.");
        }
    }
}
