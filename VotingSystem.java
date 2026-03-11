import java.util.*;

/*
 * Digital Voting System using DSA
 * --------------------------------
 * CO1: Searching & Sorting Algorithms
 * CO2: Abstract Data Type (Linked List for Voters)
 * CO3: Stacks, Queues & PriorityQueue
 * CO4: HashMap for fast vote lookup (Receipts)
 */

/* ================= CO1 & CO3 Candidate Class ================= */
class Candidate {
    String name;
    int votes;

    Candidate(String name) {
        this.name = name;
        this.votes = 0;
    }
}

/* ================= CO2: Linked List ADT for Voters ================= */
class VoterNode {
    String id;
    int age;
    boolean voted;
    VoterNode next;

    VoterNode(String id, int age) {
        this.id = id;
        this.age = age;
        this.voted = false;
        this.next = null;
    }
}

public class VotingSystem {

    /* ================= CO2: Linked List Head ================= */
    private VoterNode head = null;

    /* ================= CO4: HashMap for Receipts ================= */
    private HashMap<String, String> receipts = new HashMap<>();

    /* ================= CO3: Queue & Stack for Voting Workflow ================= */
    private Queue<String> voteQueue = new LinkedList<>();
    private Stack<String> voteStack = new Stack<>();

    /* ================= CO1: Candidate Storage ================= */
    private ArrayList<Candidate> candidates = new ArrayList<>();
    private Scanner sc = new Scanner(System.in);

    /* ================= Constructor ================= */
    VotingSystem() {
        candidates.add(new Candidate("BJP"));
        candidates.add(new Candidate("INC"));
        candidates.add(new Candidate("AAP"));
        candidates.add(new Candidate("NPP"));
        candidates.add(new Candidate("NOTA"));
    }

    /* ================= CO2: Insert Voter ================= */
    void addVoter(String id, int age) {
        VoterNode newNode = new VoterNode(id, age);
        newNode.next = head;
        head = newNode;
    }

    /* ================= CO1: Linear Search for Voter ================= */
    VoterNode findVoter(String id) {
        VoterNode temp = head;
        while (temp != null) {
            if (temp.id.equals(id))
                return temp;
            temp = temp.next;
        }
        return null;
    }

    /* ================= CO1: Binary Search for Candidate ================= */
    int binarySearchCandidate(String name) {
        Collections.sort(candidates, Comparator.comparing(c -> c.name));
        int left = 0, right = candidates.size() - 1;
        while (left <= right) {
            int mid = (left + right) / 2;
            int cmp = candidates.get(mid).name.compareTo(name);
            if (cmp == 0) return mid;
            else if (cmp < 0) left = mid + 1;
            else right = mid - 1;
        }
        return -1;
    }

    /* ================= CO1: Bubble Sort for Candidates by Votes ================= */
    void bubbleSortCandidates() {
        int n = candidates.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (candidates.get(j).votes < candidates.get(j + 1).votes) {
                    Candidate temp = candidates.get(j);
                    candidates.set(j, candidates.get(j + 1));
                    candidates.set(j + 1, temp);
                }
            }
        }
    }

    /* ================= CO2: Traverse Linked List ================= */
    void showVoters() {
        VoterNode temp = head;
        if (temp == null) {
            System.out.println("No voters registered");
            return;
        }
        while (temp != null) {
            System.out.println("ID: " + temp.id + " Age: " + temp.age + " Voted: " + temp.voted);
            temp = temp.next;
        }
    }

    /* ================= CO3: Voting Using Queue ================= */
    void vote(VoterNode voter) {
        if (voter.voted) {
            System.out.println("Already voted!");
            return;
        }
        System.out.println("\nCandidates:");
        for (int i = 0; i < candidates.size(); i++) {
            System.out.println((i + 1) + ". " + candidates.get(i).name);
        }
        System.out.print("Choose candidate (number): ");
        int choice = sc.nextInt();
        Candidate c = candidates.get(choice - 1);
        voteQueue.add(c.name);
        processVote(c, voter);
    }

    /* ================= CO3: Process Vote & CO4: Store Receipt ================= */
    void processVote(Candidate c, VoterNode voter) {
        voteQueue.poll(); // remove from queue
        c.votes++;        // increment vote
        voter.voted = true;
        receipts.put(voter.id, c.name); // CO4: Record in HashMap
        voteStack.push(voter.id);       // CO3: Track voter history
        System.out.println("Vote recorded for " + c.name);
    }

    /* ================= CO4: Show Receipt ================= */
    void showReceipt(VoterNode voter) {
        System.out.println("\n----- Voting Receipt -----");
        System.out.println("Voter ID : " + voter.id);
        System.out.println("Age      : " + voter.age);
        if (!voter.voted) {
            System.out.println("Voted    : No");
            System.out.println("Candidate: Not voted yet");
        } else {
            System.out.println("Voted    : Yes");
            System.out.println("Candidate: " + receipts.get(voter.id));
        }
    }

    /* ================= CO3: Priority Queue Winner ================= */
    void showWinner() {
        PriorityQueue<Candidate> pq = new PriorityQueue<>((a, b) -> b.votes - a.votes);
        pq.addAll(candidates);
        Candidate winner = pq.poll();
        if (winner.votes == 0) System.out.println("No votes yet");
        else System.out.println("Winner: " + winner.name + " Votes: " + winner.votes);
    }

    /* ================= MENU ================= */
    void mainMenu() {
        while (true) {
            System.out.println("\n===== DIGITAL VOTING SYSTEM =====");
            System.out.println("1. Voter Login");
            System.out.println("2. Admin Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1: voterLogin(); break;
                case 2: adminLogin(); break;
                case 3: System.out.println("Exiting system..."); System.exit(0);
                default: System.out.println("Invalid choice!");
            }
        }
    }

    void voterLogin() {
        System.out.print("Enter Voter ID: "); String id = sc.nextLine();
        System.out.print("Enter Age: "); int age = sc.nextInt(); sc.nextLine();
        VoterNode voter = findVoter(id);
        if (voter == null) { addVoter(id, age); voter = findVoter(id); System.out.println("Voter registered successfully."); }
        if (voter.age < 18) { System.out.println("You must be 18+ to vote."); return; }
        voterDashboard(voter);
    }

    void voterDashboard(VoterNode voter) {
        while (true) {
            System.out.println("\n----- Voter Dashboard -----");
            System.out.println("1. View Profile");
            System.out.println("2. Vote");
            System.out.println("3. View Receipt");
            System.out.println("4. Logout");
            System.out.print("Enter choice: "); int choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1: System.out.println("Voter ID: " + voter.id + " Age: " + voter.age + " Voted: " + voter.voted); break;
                case 2: vote(voter); break;
                case 3: showReceipt(voter); break;
                case 4: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    void adminLogin() {
        String ADMIN_ID = "admin"; String ADMIN_PASS = "admin123";
        System.out.print("Enter Admin ID: "); String id = sc.nextLine();
        System.out.print("Enter Password: "); String pass = sc.nextLine();
        if (id.equals(ADMIN_ID) && pass.equals(ADMIN_PASS)) { adminDashboard(); }
        else System.out.println("Invalid Admin Credentials");
    }

    void adminDashboard() {
        while (true) {
            System.out.println("\n----- Admin Dashboard -----");
            System.out.println("1. View Voters");
            System.out.println("2. Show Winner");
            System.out.println("3. Reset Election");
            System.out.println("4. Logout");
            System.out.print("Enter choice: "); int choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1: showVoters(); break;
                case 2: showWinner(); break;
                case 3: resetElection(); break;
                case 4: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

   void resetElection() {
    // Reset votes for all candidates
    for (Candidate c : candidates) {
        c.votes = 0;
    }

    // Clear receipts and vote workflow
    receipts.clear();
    voteQueue.clear();
    voteStack.clear();

    // Reset all voters' voted status
    VoterNode temp = head;
    while (temp != null) {
        temp.voted = false;
        temp = temp.next;
    }

    System.out.println("Election Reset Successfully. All voters can vote again.");
}

    public static void main(String[] args) {
        VotingSystem vs = new VotingSystem();
        vs.mainMenu();
    }
}