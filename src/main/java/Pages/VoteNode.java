package Pages;

import java.util.LinkedList;

public class VoteNode {

    int age;
    LinkedList<String> candidates;
    VoteNode left;
    VoteNode right;

    VoteNode(int age) {
        this.age = age;
        candidates = new LinkedList<>();
        left = null;
        right = null;
    }
}
