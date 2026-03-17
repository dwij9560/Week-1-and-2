import java.util.*;

public class FlashSaleInventory {

    private HashMap<String, Integer> stock = new HashMap<>();
    private HashMap<String, Queue<Integer>> waitingList = new HashMap<>();

    // Add product
    public void addProduct(String productId, int quantity) {
        stock.put(productId, quantity);
        waitingList.put(productId, new LinkedList<>());
    }

    // Check stock
    public int checkStock(String productId) {
        return stock.getOrDefault(productId, 0);
    }

    // Purchase item (thread safe)
    public synchronized void purchaseItem(String productId, int userId) {

        int currentStock = stock.getOrDefault(productId, 0);

        if (currentStock > 0) {
            stock.put(productId, currentStock - 1);

            System.out.println("Success! User " + userId +
                    " purchased " + productId +
                    ". Remaining stock: " + (currentStock - 1));
        }
        else {
            Queue<Integer> queue = waitingList.get(productId);
            queue.add(userId);

            System.out.println("Stock unavailable. User " + userId +
                    " added to waiting list at position " + queue.size());
        }
    }

    // Main method inside the same class
    public static void main(String[] args) {

        FlashSaleInventory manager = new FlashSaleInventory();

        manager.addProduct("IPHONE15_256GB", 3);

        System.out.println("Stock Available: " +
                manager.checkStock("IPHONE15_256GB"));

        manager.purchaseItem("IPHONE15_256GB", 12345);
        manager.purchaseItem("IPHONE15_256GB", 67890);
        manager.purchaseItem("IPHONE15_256GB", 11111);
        manager.purchaseItem("IPHONE15_256GB", 99999);
        manager.purchaseItem("IPHONE15_256GB", 55555);
    }
}