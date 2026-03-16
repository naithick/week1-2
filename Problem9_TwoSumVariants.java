import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Problem9_TwoSumVariants {

    static class Transaction {
        int id;
        double amount;
        String merchant;
        String time;
        String account;

        Transaction(int id, double amount, String merchant, String time, String account) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.time = time;
            this.account = account;
        }
    }

    static List<Transaction> allTransactions = new ArrayList<>();

    static void addTransaction(int id, double amount, String merchant, String time, String account) {
        allTransactions.add(new Transaction(id, amount, merchant, time, account));
    }

    // HashMap<complement, transaction> for two-sum O(1) lookup
    static void findTwoSum(double target) {
        System.out.println("findTwoSum(target=" + target + ") →");
        HashMap<Double, Transaction> complementMap = new HashMap<>();
        List<String> results = new ArrayList<>();

        for (Transaction t : allTransactions) {
            Transaction match = complementMap.get(target - t.amount);
            if (match != null) {
                results.add("  (id:" + match.id + ", id:" + t.id + ") // " + match.amount + " + " + t.amount);
            }
            complementMap.put(t.amount, t);
        }

        if (results.isEmpty()) System.out.println("  No pairs found.");
        else for (String r : results) System.out.println(r);
        System.out.println();
    }

    // Filter by timestamp first, then use two-sum
    static void findTwoSumWithTimeWindow(double target, int windowMinutes) {
        System.out.println("findTwoSumWithTimeWindow(target=" + target + ", window=" + windowMinutes + "min) →");
        List<String> results = new ArrayList<>();

        for (int i = 0; i < allTransactions.size(); i++) {
            Transaction t1 = allTransactions.get(i);
            for (int j = i + 1; j < allTransactions.size(); j++) {
                Transaction t2 = allTransactions.get(j);
                int timeDiff = getTimeDiffMinutes(t1.time, t2.time);
                if (timeDiff <= windowMinutes && Math.abs(t2.amount - (target - t1.amount)) < 0.01) {
                    results.add("  (id:" + t1.id + ", id:" + t2.id + ") // " + t1.amount + " + " + t2.amount + " [within " + timeDiff + " min]");
                }
            }
        }

        if (results.isEmpty()) System.out.println("  No pairs found within " + windowMinutes + " min window.");
        else for (String r : results) System.out.println(r);
        System.out.println();
    }

    static int getTimeDiffMinutes(String time1, String time2) {
        String[] p1 = time1.split(":");
        String[] p2 = time2.split(":");
        return Math.abs((Integer.parseInt(p1[0]) * 60 + Integer.parseInt(p1[1])) -
                (Integer.parseInt(p2[0]) * 60 + Integer.parseInt(p2[1])));
    }

    // K-Sum: recursive with hash table memoization
    static void findKSum(int k, double target) {
        System.out.println("findKSum(k=" + k + ", target=" + target + ") →");
        List<List<Transaction>> results = new ArrayList<>();
        findKSumHelper(k, target, 0, new ArrayList<>(), results);

        if (results.isEmpty()) System.out.println("  No combinations found.");
        else {
            for (List<Transaction> combo : results) {
                StringBuilder sb = new StringBuilder("  (");
                StringBuilder amounts = new StringBuilder(" // ");
                for (int i = 0; i < combo.size(); i++) {
                    if (i > 0) { sb.append(", "); amounts.append("+"); }
                    sb.append("id:" + combo.get(i).id);
                    amounts.append(combo.get(i).amount);
                }
                System.out.println(sb.append(")").append(amounts));
            }
        }
        System.out.println();
    }

    static void findKSumHelper(int k, double target, int startIndex, List<Transaction> current, List<List<Transaction>> results) {
        if (k == 2) {
            HashMap<Double, Transaction> complementMap = new HashMap<>();
            for (int i = startIndex; i < allTransactions.size(); i++) {
                Transaction t = allTransactions.get(i);
                Transaction match = complementMap.get(target - t.amount);
                if (match != null) {
                    List<Transaction> combo = new ArrayList<>(current);
                    combo.add(match);
                    combo.add(t);
                    results.add(combo);
                }
                complementMap.put(t.amount, t);
            }
            return;
        }
        for (int i = startIndex; i < allTransactions.size(); i++) {
            current.add(allTransactions.get(i));
            findKSumHelper(k - 1, target - allTransactions.get(i).amount, i + 1, current, results);
            current.remove(current.size() - 1);
        }
    }

    // HashMap<amount|merchant, List<Transaction>> for duplicate detection
    static void detectDuplicates() {
        System.out.println("detectDuplicates() →");
        HashMap<String, List<Transaction>> groupMap = new HashMap<>();

        for (Transaction t : allTransactions) {
            String key = t.amount + "|" + t.merchant;
            List<Transaction> group = groupMap.get(key);
            if (group == null) { group = new ArrayList<>(); groupMap.put(key, group); }
            group.add(t);
        }

        boolean found = false;
        for (Map.Entry<String, List<Transaction>> entry : groupMap.entrySet()) {
            List<Transaction> group = entry.getValue();
            if (group.size() > 1) {
                HashMap<String, List<Integer>> accountMap = new HashMap<>();
                for (Transaction t : group) {
                    List<Integer> ids = accountMap.get(t.account);
                    if (ids == null) { ids = new ArrayList<>(); accountMap.put(t.account, ids); }
                    ids.add(t.id);
                }
                if (accountMap.size() > 1) {
                    found = true;
                    Transaction sample = group.get(0);
                    System.out.print("  {amount:" + sample.amount + ", merchant:\"" + sample.merchant + "\", accounts:[");
                    List<String> accounts = new ArrayList<>(accountMap.keySet());
                    for (int i = 0; i < accounts.size(); i++) { if (i > 0) System.out.print(", "); System.out.print(accounts.get(i)); }
                    System.out.println("]} ⚠ SUSPICIOUS");
                }
            }
        }
        if (!found) System.out.println("  No duplicate transactions detected.");
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println("=== Two-Sum Problem Variants for Financial Transactions ===\n");

        addTransaction(1, 500.00, "Store A", "10:00", "acc1");
        addTransaction(2, 300.00, "Store B", "10:15", "acc2");
        addTransaction(3, 200.00, "Store C", "10:30", "acc3");
        addTransaction(4, 150.00, "Store D", "11:00", "acc4");
        addTransaction(5, 350.00, "Store E", "11:15", "acc5");
        addTransaction(6, 500.00, "Store A", "10:05", "acc6");
        addTransaction(7, 700.00, "Store F", "13:00", "acc7");
        addTransaction(8, 300.00, "Store G", "14:00", "acc8");
        addTransaction(9, 100.00, "Store H", "10:20", "acc9");
        addTransaction(10, 400.00, "Store I", "10:45", "acc10");
        System.out.println("Loaded " + allTransactions.size() + " transactions.\n");

        findTwoSum(500);
        findTwoSumWithTimeWindow(500, 60);
        findKSum(3, 1000);
        detectDuplicates();

        System.out.println("--- Performance Benchmark ---");
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            HashMap<Double, Transaction> testMap = new HashMap<>();
            for (Transaction t : allTransactions) {
                testMap.get(500 - t.amount);
                testMap.put(t.amount, t);
            }
        }
        long elapsed = System.nanoTime() - startTime;
        System.out.println("10,000 two-sum searches completed in " + (elapsed / 1000000) + "ms");
        System.out.println("Average time: " + String.format("%.3f", elapsed / 10000000.0) + "ms");
    }
}
