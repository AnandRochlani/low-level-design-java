// ROUND 5 — Dependency Inversion Principle
//
// BROKEN: the policy (place an order) hard-wires the detail (MySQL).
// You cannot unit-test OrderServiceBad without a database.

import java.util.ArrayList;
import java.util.List;

class MySqlOrderRepoBad {

    void save(String orderId) {
        System.out.println("  [mysql] saved " + orderId);
    }
}

class OrderServiceBad {

    private final MySqlOrderRepoBad repo = new MySqlOrderRepoBad();

    void place(String orderId) {
        repo.save(orderId);
    }
}

// FIXED: both sides depend on the abstraction; the caller decides the detail.

interface OrderRepo {

    void save(String orderId);
}

class MySqlOrderRepo implements OrderRepo {

    public void save(String orderId) {
        System.out.println("  [mysql] saved " + orderId);
    }
}

class InMemoryOrderRepo implements OrderRepo {

    private final List<String> saved = new ArrayList<>();

    public void save(String orderId) {
        saved.add(orderId);
    }

    int count() {
        return saved.size();
    }
}

class OrderService {

    private final OrderRepo repo;

    OrderService(OrderRepo repo) {
        this.repo = repo;
    }

    void place(String orderId) {
        repo.save(orderId);
    }
}
