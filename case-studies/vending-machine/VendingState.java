/**
 * Every state answers the same four questions - and gives different answers.
 * Sealed: the set of states is closed, so the compiler helps us keep it complete.
 */
public sealed interface VendingState permits IdleState, HasMoneyState, DispensingState {

    String name();

    void insertCoin(VendingMachine machine, Coin coin);

    void selectItem(VendingMachine machine, String code);

    void dispense(VendingMachine machine);

    void refund(VendingMachine machine);
}

/** Nothing inserted yet. The only useful thing you can do is put money in. */
final class IdleState implements VendingState {

    public String name() {
        return "IDLE";
    }

    public void insertCoin(VendingMachine machine, Coin coin) {
        machine.addToBalance(coin);
        System.out.println("  accepted " + coin + " | balance = " + machine.balanceLabel());
        machine.setState(new HasMoneyState());
    }

    public void selectItem(VendingMachine machine, String code) {
        System.out.println("  ! insert money first");
    }

    public void dispense(VendingMachine machine) {
        System.out.println("  ! nothing selected");
    }

    public void refund(VendingMachine machine) {
        System.out.println("  ! no money to refund");
    }
}

/** Money is in. Now a selection is legal - and so is more money. */
final class HasMoneyState implements VendingState {

    public String name() {
        return "HAS_MONEY";
    }

    public void insertCoin(VendingMachine machine, Coin coin) {
        machine.addToBalance(coin);
        System.out.println("  accepted " + coin + " | balance = " + machine.balanceLabel());
    }

    public void selectItem(VendingMachine machine, String code) {
        Item item = machine.inventory().find(code).orElse(null);
        if (item == null) {
            System.out.println("  ! no such slot: " + code);
            return;
        }
        if (!machine.inventory().isAvailable(code)) {
            System.out.println("  ! sold out: " + item.name());
            return;
        }
        if (machine.balance() < item.priceInPaise()) {
            System.out.println("  ! need " + item.priceLabel() + ", balance = " + machine.balanceLabel());
            return;
        }
        machine.setSelection(item);
        System.out.println("  selected " + item.name() + " (" + item.priceLabel() + ")");
        machine.setState(new DispensingState());
        machine.dispense();
    }

    public void dispense(VendingMachine machine) {
        System.out.println("  ! select an item first");
    }

    public void refund(VendingMachine machine) {
        System.out.println("  refunded " + machine.balanceLabel());
        machine.clearBalance();
        machine.setState(new IdleState());
    }
}

/** Mid-transaction. Coins are refused here - this is the state that stops double-vending. */
final class DispensingState implements VendingState {

    public String name() {
        return "DISPENSING";
    }

    public void insertCoin(VendingMachine machine, Coin coin) {
        System.out.println("  ! busy dispensing, coin returned");
    }

    public void selectItem(VendingMachine machine, String code) {
        System.out.println("  ! busy dispensing");
    }

    public void dispense(VendingMachine machine) {
        Item item = machine.selection();
        machine.inventory().removeOne(item.code());
        int change = machine.balance() - item.priceInPaise();
        System.out.println("  dispensed " + item.name() + " | change = Rs." + (change / 100)
                + " | " + item.name() + " left = " + machine.inventory().remaining(item.code()));
        machine.clearBalance();
        machine.setSelection(null);
        machine.setState(new IdleState());
    }

    public void refund(VendingMachine machine) {
        System.out.println("  ! too late to refund");
    }
}
