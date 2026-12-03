package Pages;

public class VoterCandidateGraph {

    VoteNode root;

    VoterCandidateGraph() {
        root = null;
    }

    public void addEdge(int age, String candidateName) {
        root = addRecursive(root, age, candidateName);
    }

    public VoteNode addRecursive(VoteNode current, int age, String candidateName) {
        if (current == null) {
            VoteNode node = new VoteNode(age);
            node.candidates.add(candidateName);
            return node;
        }

        if (age < current.age) {
            current.left = addRecursive(current.left, age, candidateName);
        } else if (age > current.age) {
            current.right = addRecursive(current.right, age, candidateName);
        } else {
            current.candidates.add(candidateName);
        }

        return current;
    }


    public int getVoteCount(String ageGroup) {
        return countInGroup(root, ageGroup);
    }

    private int countInGroup(VoteNode node, String ageGroup) {
        if (node == null) {
            return 0;
        }

        int count = 0;

        if (inGroup(node.age, ageGroup)) {
            count += node.candidates.size();
        }

        count += countInGroup(node.left, ageGroup);
        count += countInGroup(node.right, ageGroup);

        return count;
    }

    private boolean inGroup(int age, String ageGroup) {
        if (ageGroup.equals("18 - 30")) {
            return age >= 18 && age <= 30;
        } else if (ageGroup.equals("31 - 45")) {
            return age >= 31 && age <= 45;
        } else if (ageGroup.equals("46 - 60")) {
            return age >= 46 && age <= 60;
        } else {
            return age >= 61;
        }
    }

    public void clear() {
        root = null;
    }


    public void traversalInOrder(VoteNode node) {
        if (node != null) {
            traversalInOrder(node.left);
            System.out.println("Age " + node.age + ": " + node.candidates);
            traversalInOrder(node.right);
        }
    }

    @Override
    public String toString() {
        return "VoterCandidateGraph (BST by age)";
    }
}
