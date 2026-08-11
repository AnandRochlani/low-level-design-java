// ROUND 2 — Open/Closed Principle
//
// BROKEN: every new shipping type reopens this method and re-tests the whole class.

class ShippingBad {

    int costInPaise(String type, int weightGrams) {
        if (type.equals("STANDARD")) {
            return weightGrams * 2;
        } else if (type.equals("EXPRESS")) {
            return weightGrams * 5;
        }
        return 0;
    }
}

// FIXED: open for extension (a new file), closed for modification (no old file touched).

interface ShippingRate {

    int costInPaise(int weightGrams);
}

class StandardRate implements ShippingRate {

    public int costInPaise(int weightGrams) {
        return weightGrams * 2;
    }
}

class ExpressRate implements ShippingRate {

    public int costInPaise(int weightGrams) {
        return weightGrams * 5;
    }
}

// Added later. Nothing above this line was edited.
class SameDayRate implements ShippingRate {

    public int costInPaise(int weightGrams) {
        return weightGrams * 9 + 5000;
    }
}

class Shipping {

    private final ShippingRate rate;

    Shipping(ShippingRate rate) {
        this.rate = rate;
    }

    int quote(int weightGrams) {
        return rate.costInPaise(weightGrams);
    }
}
