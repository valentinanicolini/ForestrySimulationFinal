import java.io.Serializable;

public class Tree implements Serializable {
    enum Species { BIRCH, MAPLE, FIR }
    private Species treeSpecies;  // Type of tree
    private int plantingYear;     // Year the tree was planted
    private double currentHeight; // Current height of the tree
    private double growthPercent; // Annual growth rate as a percentage

    // Constructor for tree initialization
    public Tree(Species treeSpecies, int plantingYear, double currentHeight, double growthPercent) {
        this.treeSpecies = treeSpecies;
        this.plantingYear = plantingYear;
        this.currentHeight = currentHeight;
        this.growthPercent = growthPercent;
    }

    // Simulates the growth of the tree by increasing its height
    public void simulateGrowth() {
        currentHeight += currentHeight * growthPercent / 100;
    }

    // Getter for tree species
    public Species getSpecies() {
        return treeSpecies;
    }

    // Getter for current height of the tree
    public double getHeight() {
        return currentHeight;
    }

    // Replaces this tree with another tree
    public void replaceWithNewTree(Tree otherTree) {
        this.treeSpecies = otherTree.treeSpecies;
        this.plantingYear = otherTree.plantingYear;
        this.currentHeight = otherTree.currentHeight;
        this.growthPercent = otherTree.growthPercent;
    }

    // Getter for the year the tree was planted
    public int getYearPlanted() {
        return this.plantingYear;
    }

    // Getter for growth rate percentage
    public double getGrowthRate() {
        return this.growthPercent;
    }

    // Returns a formatted string representation of the tree
    @Override
    public String toString() {
        return String.format("%s %d %.2f' %.1f%%", treeSpecies, plantingYear, currentHeight, growthPercent * 100);
    }
}
