/**
 * A card is a pointer to an account, not an account.
 * State yes, behaviour barely, identity no -> record.
 */
public record Card(String number, String accountId, String holder) {

    public String masked() {
        return "****" + number.substring(number.length() - 4);
    }
}
