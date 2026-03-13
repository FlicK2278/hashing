import java.util.*;
import java.text.*;

class Transaction {
    int id;
    double amount;
    String merchant;
    String account;
    long timestamp;

    public Transaction(int id, double amount, String merchant, String account, String time) throws ParseException {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        this.timestamp = sdf.parse(time).getTime();
    }

    public String toString() {
        return "id:" + id + ", amount:" + amount + ", merchant:" + merchant + ", account:" + account;
    }
}

public class prob9 {

    public List<int[]> findTwoSum(List<Transaction> txns, double target) {
        Map<Double, Transaction> complementMap = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : txns) {
            double complement = target - t.amount;
            if (complementMap.containsKey(t.amount)) {
                result.add(new int[]{complementMap.get(t.amount).id, t.id});
            } else {
                complementMap.put(complement, t);
            }
        }
        return result;
    }

    public List<int[]> findTwoSumTimeWindow(List<Transaction> txns, double target, long windowMs) {
        List<int[]> result = new ArrayList<>();
        txns.sort(Comparator.comparingLong(t -> t.timestamp));

        Map<Double, Transaction> complementMap = new HashMap<>();

        for (Transaction t : txns) {
            double complement = target - t.amount;
            if (complementMap.containsKey(t.amount)) {
                Transaction t2 = complementMap.get(t.amount);
                if (Math.abs(t.timestamp - t2.timestamp) <= windowMs) {
                    result.add(new int[]{t2.id, t.id});
                }
            }
            complementMap.put(complement, t);
        }
        return result;
    }

    public List<List<Integer>> findKSum(List<Transaction> txns, int k, double target) {
        List<List<Integer>> res = new ArrayList<>();
        txns.sort(Comparator.comparingDouble(t -> t.amount));
        backtrack(txns, k, 0, target, new ArrayList<>(), res);
        return res;
    }

    private void backtrack(List<Transaction> txns, int k, int start, double target,
                           List<Integer> path, List<List<Integer>> res) {
        if (k == 0 && Math.abs(target) < 1e-6) {
            res.add(new ArrayList<>(path));
            return;
        }
        if (k == 0 || start == txns.size()) return;

        for (int i = start; i < txns.size(); i++) {
            path.add(txns.get(i).id);
            backtrack(txns, k - 1, i + 1, target - txns.get(i).amount, path, res);
            path.remove(path.size() - 1);
        }
    }

    public List<Map<String, Object>> detectDuplicates(List<Transaction> txns) {
        Map<String, List<String>> map = new HashMap<>();
        for (Transaction t : txns) {
            String key = t.amount + "|" + t.merchant;
            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t.account);
        }

        List<Map<String, Object>> duplicates = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            Set<String> uniqueAccounts = new HashSet<>(entry.getValue());
            if (uniqueAccounts.size() > 1) {
                String[] parts = entry.getKey().split("\\|");
                Map<String, Object> dup = new HashMap<>();
                dup.put("amount", Double.parseDouble(parts[0]));
                dup.put("merchant", parts[1]);
                dup.put("accounts", new ArrayList<>(uniqueAccounts));
                duplicates.add(dup);
            }
        }
        return duplicates;
    }

    public static void main(String[] args) throws Exception {
        List<Transaction> txns = Arrays.asList(
                new Transaction(1, 500, "Store A", "acc1", "10:00"),
                new Transaction(2, 300, "Store B", "acc2", "10:15"),
                new Transaction(3, 200, "Store C", "acc3", "10:30"),
                new Transaction(4, 500, "Store A", "acc2", "10:45")
        );

        prob9 solver = new prob9();

        System.out.println("Two-Sum (target=500):");
        for (int[] pair : solver.findTwoSum(txns, 500)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nTwo-Sum within 1 hour (target=500):");
        for (int[] pair : solver.findTwoSumTimeWindow(txns, 500, 3600 * 1000)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nK-Sum (k=3, target=1000):");
        for (List<Integer> group : solver.findKSum(txns, 3, 1000)) {
            System.out.println(group);
        }

        System.out.println("\nDuplicate detection:");
        for (Map<String, Object> dup : solver.detectDuplicates(txns)) {
            System.out.println(dup);
        }
    }
}
