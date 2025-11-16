public class CartItem {
    private Item item;
    private int selectedQty;

    public CartItem(Item item, int selectedQty) {
        this.item = item;
        this.selectedQty = selectedQty;
    }

    public Item getItem() { return item; }
    public int getQty() { return selectedQty; }
    public void setQty(int q) { selectedQty = q; }
    public double lineTotal() { return selectedQty * item.getPrice(); }
}