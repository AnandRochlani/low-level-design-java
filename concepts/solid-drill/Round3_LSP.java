// ROUND 3 — Liskov Substitution Principle
//
// BROKEN: FixedDepositBad IS-A AccountBad on paper, but it cannot honour
// withdraw(). Any code holding an AccountBad reference now has to know
// which subclass it really got — which is exactly what polymorphism was for.

class AccountBad {

    protected int balanceInPaise;

    void deposit(int paise) {
        balanceInPaise += paise;
    }

    void withdraw(int paise) {
        balanceInPaise -= paise;
    }
}

class FixedDepositBad extends AccountBad {

    @Override
    void withdraw(int paise) {
        throw new UnsupportedOperationException("FD cannot be withdrawn before maturity");
    }
}

// FIXED: withdrawing is not part of being an account. Move it to a capability
// that only the accounts which can actually do it declare.

abstract class Account {

    protected int balanceInPaise;

    void deposit(int paise) {
        balanceInPaise += paise;
    }

    int balanceInPaise() {
        return balanceInPaise;
    }
}

interface Withdrawable {

    void withdraw(int paise);
}

class SavingsAccount extends Account implements Withdrawable {

    public void withdraw(int paise) {
        balanceInPaise -= paise;
    }
}

class FixedDeposit extends Account {

    int valueAtMaturity() {
        return balanceInPaise * 107 / 100;
    }
}
