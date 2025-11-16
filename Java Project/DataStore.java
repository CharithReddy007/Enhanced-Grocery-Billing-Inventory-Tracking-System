import java.util.*;

public class DataStore {
    private List<Item> inventory = new ArrayList<>();
    private int nextId = 1;

    public DataStore() {
        addItem("Rice 5kg", 240, 20);
        addItem("Sugar 1kg", 48, 30);
        addItem("Milk 1L", 45, 25);
        addItem("Oil 1L", 140, 18);
        addItem("Eggs 12pc", 75, 15);
    }

    public Item addItem(String name, double price, int qty) {
        Item it = new Item(nextId++, name, price, qty);
        inventory.add(it);
        return it;
    }

    public boolean updateItem(int id, String name, double price, int qty) {
        Item it = getById(id);
        if (it == null) return false;
        it.setName(name);
        it.setPrice(price);
        it.setQty(qty);
        return true;
    }

    public boolean deleteItem(int id) {
        return inventory.removeIf(it -> it.getId() == id);
    }

    public Item getById(int id) {
        for (Item it : inventory)
            if (it.getId() == id) return it;
        return null;
    }

    public List<Item> search(String q) {
        q = q.toLowerCase();
        List<Item> out = new ArrayList<>();
        for (Item it : inventory) {
            if (it.getName().toLowerCase().contains(q) || String.valueOf(it.getId()).equals(q)) {
                out.add(it);
            }
        }
        return out;
    }

    public List<Item> all() {
        return new ArrayList<>(inventory);
    }

    public boolean reduceStock(int id, int qty) {
        Item it = getById(id);
        if (it == null || it.getQty() < qty) return false;
        it.setQty(it.getQty() - qty);
        return true;
    }
}