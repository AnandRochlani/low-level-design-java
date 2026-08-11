import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The bank is a separate thing from the ATM. In production it is on the other
 * end of a network call - which is exactly why mid-transaction failure is the
 * interesting question in this problem.
 */
public class Bank {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public void open(Account account) {
        accounts.put(account.id(), account);
    }

    Account accountFor(Card card) {
        return accounts.get(card.accountId());
    }
}
