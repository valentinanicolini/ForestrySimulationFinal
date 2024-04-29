import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

public class Forest implements Serializable {
    private String forestName;          // Name of the forest
    private ArrayList<Tree> forestTrees; // List of trees in the forest
    private static final long serialVersionUID = 1L;

    // Constructor for forest initialization
    public Forest(String forestName) {
        this.forestName = forestName;
        this.forestTrees = new ArrayList<>();
    }

    // Returns the list of trees
    public ArrayList<Tree> getTrees() {
        return this.forestTrees;
    }

    // Adds a tree to the forest
    public void addTree(Tree newTree) {
        forestTrees.add(newTree);
    }

    // Removes a tree from the forest by index
    public void cutDownTree(int index) {
        if (index >= 0 && index < forestTrees.size()) {
            forestTrees.remove(index);
        }
    }

    // Simulates growth for all trees in the forest
    public void simulateGrowth() {
        for (Tree tree : forestTrees) {
            tree.simulateGrowth();
        }
    }

    // Replaces trees taller than a specified height with new trees
    public void reapTrees(double maxHeight) {
        Random rand = new Random();
        for (int i = 0; i < forestTrees.size(); i++) {
            Tree oldTree = forestTrees.get(i);
            if (oldTree.getHeight() > maxHeight) {
                Tree newTree = generateRandomTree();
                System.out.printf("Reaping the tall tree %s %d %.2f' %.1f%%%n",
                        oldTree.getSpecies(),
                        oldTree.getYearPlanted(),
                        oldTree.getHeight(),
                        oldTree.getGrowthRate() * 100);
                System.out.printf("Replaced with new tree %s %d %.2f' %.1f%%%n",
                        newTree.getSpecies(),
                        newTree.getYearPlanted(),
                        newTree.getHeight(),
                        newTree.getGrowthRate() * 100);
                forestTrees.set(i, newTree);
            }
        }
    }

    // Generates a random tree with random characteristics
    public Tree generateRandomTree() {
        Random rand = new Random();
        Tree.Species[] speciesValues = Tree.Species.values();
        double initialHeight = 10 + rand.nextDouble() * 10; // Initial height between 10 to 20 feet
        double initialGrowthRate = 10 + rand.nextDouble() * 10; // Initial growth rate between 10% to 20%
        return new Tree(speciesValues[rand.nextInt(speciesValues.length)], 2024, initialHeight, initialGrowthRate / 100);
    }

    // Returns the name of the forest
    public String getName() {
        return this.forestName;
    }

    // Loads trees from a CSV file into the forest
    public void loadTreesFromCSV(String filename) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length == 4) {
                    Tree.Species species = Tree.Species.valueOf(values[0].trim().toUpperCase());
                    int yearPlanted = Integer.parseInt(values[1].trim());
                    double height = Double.parseDouble(values[2].trim());
                    double growthRate = Double.parseDouble(values[3].trim());
                    this.addTree(new Tree(species, yearPlanted, height, growthRate / 100));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading CSV file: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error parsing number from CSV: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error parsing species from CSV: " + e.getMessage());
        }
    }

    // Prints all trees in the forest and their average height
    public void printForest() {
        System.out.println("Forest name: " + forestName);
        for (int i = 0; i < forestTrees.size(); i++) {
            System.out.println("     " + i + " " + forestTrees.get(i));
        }
        System.out.printf("There are %d trees, with an average height of %.2f%n", forestTrees.size(), getAverageHeight());
    }

    // Calculates and returns the average height of the trees in the forest
    private double getAverageHeight() {
        if (forestTrees.isEmpty()) return 0;
        double totalHeight = 0;
        for (Tree tree : forestTrees) {
            totalHeight += tree.getHeight();
        }
        return totalHeight / forestTrees.size();
    }
}
