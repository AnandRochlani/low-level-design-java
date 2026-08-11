public class Main {

    public static void main(String[] args) {
        VendingMachine machine = new VendingMachine();
        machine.load(new Item("A1", "Chips", 2000), 2);
        machine.load(new Item("A2", "Cola", 1500), 1);

        System.out.println("== 1. select before paying ==   state=" + machine.stateName());
        machine.selectItem("A1");

        System.out.println("== 2. pay, then buy ==          state=" + machine.stateName());
        machine.insertCoin(Coin.TEN);
        machine.insertCoin(Coin.TEN);
        machine.insertCoin(Coin.FIVE);
        machine.selectItem("A1");

        System.out.println("== 3. not enough money ==       state=" + machine.stateName());
        machine.insertCoin(Coin.TEN);
        machine.selectItem("A2");

        System.out.println("== 4. change of mind ==         state=" + machine.stateName());
        machine.refund();

        System.out.println("== 5. buy the last cola ==      state=" + machine.stateName());
        machine.insertCoin(Coin.TEN);
        machine.insertCoin(Coin.FIVE);
        machine.selectItem("A2");

        System.out.println("== 6. sold out ==               state=" + machine.stateName());
        machine.insertCoin(Coin.TEN);
        machine.insertCoin(Coin.FIVE);
        machine.selectItem("A2");
        machine.refund();

        System.out.println("== done ==                      state=" + machine.stateName());
    }
}
