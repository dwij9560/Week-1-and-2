import java.util.*;
public class TransactionAnalyzer {
    static class Transaction {
        int id;
        int amount;
        String merchant;
        String account;
        int time;
        Transaction(int id, int amount, String merchant, String account, int time) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.time = time;
        }
    }
    private List<Transaction> transactions = new ArrayList<>();
    public void addTransaction(int id, int amount, String merchant, String account, int time) {
        transactions.add(new Transaction(id, amount, merchant, account, time));
    }
    public void findTwoSum(int target) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                Transaction other = map.get(complement);
                System.out.println("Two-Sum Match → (" + other.id + ", " + t.id + ")");
            }
            map.put(t.amount, t);
        }
    }
    public void findTwoSumWithTimeWindow(int target) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                Transaction other = map.get(complement);
                if (Math.abs(t.time - other.time) <= 60) {
                    System.out.println("Time Window Pair → (" + other.id + ", " + t.id + ")");
                }
            }
            map.put(t.amount, t);
        }
    }
    public void detectDuplicates() {
        HashMap<String, List<Transaction>> map = new HashMap<>();
        for (Transaction t : transactions) {
            String key = t.amount + "_" + t.merchant;
            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t);
        }
        for (String key : map.keySet()) {
            List<Transaction> list = map.get(key);
            if (list.size() > 1) {
                System.out.println("Duplicate transactions for " + key);
                for (Transaction t : list)
                    System.out.println("Transaction ID: " + t.id + " Account: " + t.account);
            }
        }
    }
    public void findKSum(int k, int target) {
        kSumHelper(0, k, target, new ArrayList<>());
    }
    private void kSumHelper(int start, int k, int target, List<Integer> path) {
        if (k == 0 && target == 0) {
            System.out.println("K-Sum Match → " + path);
            return;
        }
        if (k == 0 || start >= transactions.size())
            return;
        for (int i = start; i < transactions.size(); i++) {
            path.add(transactions.get(i).id);
            kSumHelper(i + 1, k - 1, target - transactions.get(i).amount, path);
            path.remove(path.size() - 1);
        }
    }
    public static void main(String[] args) {
        TransactionAnalyzer analyzer = new TransactionAnalyzer();
        analyzer.addTransaction(1, 500, "StoreA", "acc1", 600);
        analyzer.addTransaction(2, 300, "StoreB", "acc2", 615);
        analyzer.addTransaction(3, 200, "StoreC", "acc3", 630);
        analyzer.addTransaction(4, 500, "StoreA", "acc4", 640);
        System.out.println("Two Sum (target=500)");
        analyzer.findTwoSum(500);
        System.out.println("\nTwo Sum with Time Window");
        analyzer.findTwoSumWithTimeWindow(500);
        System.out.println("\nDuplicate Detection");
        analyzer.detectDuplicates();
        System.out.println("\nK-Sum (k=3, target=1000)");
        analyzer.findKSum(3, 1000);
    }
}