public class Main {

    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.open(new Account("AC-1", "Anand", "1234", Money.paise(45000)));

        ATM atm = new ATM("ATM-01", bank);
        atm.loadCash(2000, 5);
        atm.loadCash(500, 5);
        atm.loadCash(200, 5);
        atm.loadCash(100, 5);

        Card card = new Card("4111111111111234", "AC-1", "Anand");

        System.out.println("ATM-01 loaded: " + atm.cashOnHand());

        System.out.println("== 1. try to bank with no card ==       state=" + atm.stateName());
        atm.select(new BalanceEnquiry());

        System.out.println("== 2. card in, wrong PIN, right PIN ==   state=" + atm.stateName());
        atm.insertCard(card);
        atm.select(new BalanceEnquiry());
        atm.enterPin("9999");
        atm.enterPin("1234");

        System.out.println("== 3. withdraw Rs.6,700 ==              state=" + atm.stateName());
        atm.select(new Withdraw(Money.paise(6700)));

        System.out.println("== 4. withdraw Rs.60,000 ==             state=" + atm.stateName());
        atm.select(new Withdraw(Money.paise(60000)));

        System.out.println("== 5. withdraw Rs.1,250 ==              state=" + atm.stateName());
        atm.select(new Withdraw(Money.paise(1250)));

        System.out.println("== 6. withdraw Rs.9,000 ==              state=" + atm.stateName());
        atm.select(new Withdraw(Money.paise(9000)));

        System.out.println("== 7. deposit Rs.5,000 ==               state=" + atm.stateName());
        atm.select(new Deposit(Money.paise(5000)));

        System.out.println("== 8. balance enquiry ==                state=" + atm.stateName());
        atm.select(new BalanceEnquiry());

        System.out.println("== 9. take the card back ==             state=" + atm.stateName());
        atm.ejectCard();
        atm.enterPin("1234");

        System.out.println("== done ==                              state=" + atm.stateName());
        System.out.println("cash left in ATM-01: " + atm.cashOnHand());
    }
}
