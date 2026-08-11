/** The context. It holds the data; the current state decides the behaviour. */
public class VendingMachine {

    private final Inventory inventory = new Inventory();
    private VendingState state = new IdleState();
    private int balance = 0;
    private Item selection;

    public void insertCoin(Coin coin) {
        state.insertCoin(this, coin);
    }

    public void selectItem(String code) {
        state.selectItem(this, code);
    }

    public void dispense() {
        state.dispense(this);
    }

    public void refund() {
        state.refund(this);
    }

    void setState(VendingState next) {
        this.state = next;
    }

    public String stateName() {
        return state.name();
    }

    Inventory inventory() {
        return inventory;
    }

    public void load(Item item, int quantity) {
        inventory.load(item, quantity);
    }

    void addToBalance(Coin coin) {
        this.balance += coin.paise();
    }

    int balance() {
        return balance;
    }

    String balanceLabel() {
        return "Rs." + (balance / 100);
    }

    void clearBalance() {
        this.balance = 0;
    }

    void setSelection(Item item) {
        this.selection = item;
    }

    Item selection() {
        return selection;
    }
}
