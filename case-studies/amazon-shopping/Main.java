import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class Main {

    public static void main(String[] args) throws Exception {
        Catalog catalog = new Catalog();
        catalog.add(new Product("P-1", "Aura ANC Headphones", "AUDIO", "S-1", 899900));
        catalog.add(new Product("P-2", "Kavach Phone Case", "MOBILE", "S-2", 49900));
        catalog.add(new Product("P-3", "Lumen Desk Lamp", "HOME", "S-1", 129900));
        catalog.add(new Product("P-4", "Tarang Bluetooth Speaker", "AUDIO", "S-3", 249900));

        Inventory inventory = new Inventory();
        inventory.stock("P-1", "BLR", 2);
        inventory.stock("P-1", "NCR", 2);
        inventory.stock("P-2", "BLR", 6);
        inventory.stock("P-3", "NCR", 2);
        inventory.stock("P-4", "BLR", 1);

        PaymentGateway gateway = new CardGateway();
        ShopService shop = new ShopService(catalog, inventory, gateway);

        System.out.println("Amazon Shopping | products=" + catalog.size()
                + " | gateway=" + gateway.name()
                + " | checkout hold=" + ShopService.HOLD_SECONDS + "s");

        System.out.println("== 1. browse the catalog ==");
        for (Product product : catalog.searchByCategory("AUDIO")) {
            System.out.printf("  %-4s %-26s %-11s seller=%s  in stock %d%n",
                    product.id(), product.title(), Money.format(product.priceInPaise()),
                    product.sellerId(), inventory.availableUnits(product.id()));
        }

        System.out.println("== 2. two customers fill their carts ==");
        Cart anaya = new Cart("anaya");
        anaya.add("P-1", 1);
        anaya.add("P-3", 1);
        Cart rohit = new Cart("rohit");
        rohit.add("P-1", 1);
        printCart(anaya, catalog);
        printCart(rohit, catalog);

        System.out.println("== 3. anaya checks out: prices freeze, units are reserved ==");
        Order a1 = shop.checkout(anaya, "12 MG Road, Bengaluru", 10).orElseThrow();
        System.out.println("  " + a1.id() + " " + a1.state() + "  total " + Money.format(a1.totalInPaise()));
        for (OrderLine line : a1.lines()) {
            System.out.println("    " + line.describe());
        }
        System.out.println("    held " + a1.reservationId() + ": "
                + inventory.reservation(a1.reservationId()).describe());
        printStock(inventory);
        System.out.println("    anaya cart after checkout: " + anaya.describe());

        System.out.println("== 4. seller S-1 raises the price of P-1 ==");
        catalog.get("P-1").changePrice(999900);
        System.out.println("    catalog  P-1 is now " + Money.format(catalog.get("P-1").priceInPaise()));
        System.out.println("    order " + a1.id() + " total " + Money.format(a1.totalInPaise())
                + "   <- UNCHANGED, the line copied the price");
        System.out.println("    rohit's cart subtotal " + Money.format(rohit.subtotalInPaise(catalog))
                + "  <- CHANGED, the cart reads the live price");

        System.out.println("== 5. payment succeeds; the order walks the state machine ==");
        PaymentGateway.Result charged = shop.pay(a1.id());
        System.out.println("    charge " + Money.format(a1.totalInPaise()) + " -> approved="
                + charged.approved() + " ref=" + charged.reference());
        System.out.println("    " + a1.id() + " is now " + a1.state()
                + "; reservation confirmed, units have left the warehouse");
        shop.ship(a1.id());
        shop.deliver(a1.id());
        System.out.println("    history " + a1.history());

        System.out.println("== 6. rohit checks out — at the NEW price ==");
        Order a2 = shop.checkout(rohit, "44 Park Street, Kolkata", 40).orElseThrow();
        System.out.println("  " + a2.id() + " " + a2.state() + "  total " + Money.format(a2.totalInPaise()));
        for (OrderLine line : a2.lines()) {
            System.out.println("    " + line.describe());
        }
        printStock(inventory);

        System.out.println("== 7. two illegal moves, refused by the table ==");
        System.out.println("    the lifecycle table:");
        for (OrderState.Transition row : OrderState.table()) {
            System.out.printf("      %-9s -> %-9s by %s%n", row.from(), row.to(), row.allowed());
        }
        refuse("customer cancels a DELIVERED order", () -> shop.cancel(a1.id(), Trigger.CUSTOMER));
        refuse("customer marks their own order PAID", () -> shop.order(a2.id()).moveTo(OrderState.PAID, Trigger.CUSTOMER));

        System.out.println("== 8. rohit cancels before paying: the held units go back ==");
        shop.cancel(a2.id(), Trigger.CUSTOMER);
        System.out.println("    " + a2.id() + " " + a2.state() + "  terminal=" + a2.state().isTerminal());
        printStock(inventory);

        System.out.println("== 9. the last unit: two checkouts at the same instant ==");
        Cart meera = new Cart("meera");
        meera.add("P-4", 1);
        Cart kabir = new Cart("kabir");
        kabir.add("P-4", 1);
        AtomicInteger placed = new AtomicInteger();
        AtomicInteger outOfStock = new AtomicInteger();
        CountDownLatch gun = new CountDownLatch(1);
        Runnable buyer = () -> {
            Cart cart = Thread.currentThread().getName().equals("t1") ? meera : kabir;
            try {
                gun.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            Optional<Order> result = shop.checkout(cart, "9 Residency Road, Bengaluru", 120);
            if (result.isPresent()) {
                placed.incrementAndGet();
            } else {
                outOfStock.incrementAndGet();
            }
        };
        Thread t1 = new Thread(buyer, "t1");
        Thread t2 = new Thread(buyer, "t2");
        t1.start();
        t2.start();
        gun.countDown();
        t1.join();
        t2.join();
        System.out.println("    P-4 on the shelf before: 1   buyers: 2");
        System.out.println("    orders placed     = " + placed.get());
        System.out.println("    out of stock      = " + outOfStock.get());
        System.out.println("    P-4 available now = " + inventory.availableUnits("P-4"));
        System.out.println("    (no exception, no oversell, no negative stock)");

        System.out.println("== 10. the winner never pays: the hold expires ==");
        List<String> swept = shop.sweepExpiredCheckouts(215);
        System.out.println("    sweeper at t=215s cancelled " + swept + " by SYSTEM");
        System.out.println("    P-4 available now = " + inventory.availableUnits("P-4"));
        Cart vikram = new Cart("vikram");
        vikram.add("P-4", 1);
        Order a4 = shop.checkout(vikram, "7 Anna Salai, Chennai", 220).orElseThrow();
        shop.pay(a4.id());
        System.out.println("    " + a4.id() + " " + a4.state() + "  " + Money.format(a4.totalInPaise())
                + "  <- the unit sold to the next customer");

        System.out.println("== 11. anaya returns the delivered order ==");
        PaymentGateway.Result refund = shop.returnOrder(a1.id());
        System.out.println("    " + a1.id() + " " + a1.state() + "  refund " + Money.format(a1.totalInPaise())
                + " ref=" + refund.reference());
        System.out.println("    refunded at the FROZEN price, not today's " + Money.format(catalog.get("P-1").priceInPaise()));
        System.out.println("    history " + a1.history());
        printStock(inventory);
    }

    private static void printCart(Cart cart, Catalog catalog) {
        System.out.printf("  %-7s cart: %-18s subtotal %s%n",
                cart.customerId(), cart.describe(), Money.format(cart.subtotalInPaise(catalog)));
    }

    private static void printStock(Inventory inventory) {
        System.out.println("    stock  P-1=" + inventory.availableUnits("P-1")
                + "  P-2=" + inventory.availableUnits("P-2")
                + "  P-3=" + inventory.availableUnits("P-3")
                + "  P-4=" + inventory.availableUnits("P-4"));
    }

    private static void refuse(String label, Runnable attempt) {
        System.out.println("    " + label + ":");
        try {
            attempt.run();
            System.out.println("      ... it went through. That is the bug.");
        } catch (IllegalStateException e) {
            System.out.println("      ! refused: " + e.getMessage());
        }
    }
}
