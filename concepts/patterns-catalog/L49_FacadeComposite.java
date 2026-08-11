// Lesson 49 — Facade & Composite
// Section 9 · The rest of the catalog (good to know)
// Run: java L49Demo

import java.util.ArrayList;
import java.util.List;

// ----------------------------------------------------------------- FACADE
// Three subsystems that already work. The facade adds no behaviour —
// it adds ONE door.

class InventoryService {
    boolean reserve(String sku, int qty) {
        System.out.println("  [inventory] reserved " + qty + " x " + sku);
        return true;
    }
}

class PaymentService {
    String charge(String card, int paise) {
        System.out.println("  [payment]   charged " + paise + " paise to " + card);
        return "PAY-1001";
    }
}

class ShippingService {
    String schedule(String sku, String address) {
        System.out.println("  [shipping]  scheduled " + sku + " -> " + address);
        return "SHIP-77";
    }
}

class OrderFacade {

    private final InventoryService inventory = new InventoryService();
    private final PaymentService payments = new PaymentService();
    private final ShippingService shipping = new ShippingService();

    String placeOrder(String sku, int qty, String card, String address) {
        if (!inventory.reserve(sku, qty)) {
            throw new IllegalStateException("out of stock: " + sku);
        }
        String paymentId = payments.charge(card, qty * 49_900);
        String shipmentId = shipping.schedule(sku, address);
        return paymentId + " / " + shipmentId;
    }
}

// -------------------------------------------------------------- COMPOSITE
// A leaf and a container answer the SAME question. The caller never asks
// which one it is holding.

interface Node {
    String name();
    int sizeInKb();
}

class FileNode implements Node {

    private final String name;
    private final int sizeInKb;

    FileNode(String name, int sizeInKb) {
        this.name = name;
        this.sizeInKb = sizeInKb;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int sizeInKb() {
        return sizeInKb;
    }
}

class FolderNode implements Node {

    private final String name;
    private final List<Node> children = new ArrayList<>();

    FolderNode(String name) {
        this.name = name;
    }

    FolderNode add(Node child) {
        children.add(child);
        return this;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int sizeInKb() {
        int total = 0;
        for (Node child : children) {
            total += child.sizeInKb();     // leaf or folder, same call
        }
        return total;
    }
}

class L49Demo {

    public static void main(String[] args) {
        OrderFacade orders = new OrderFacade();
        System.out.println("order: " + orders.placeOrder("KBD-1", 2, "**** 4242", "Pune"));

        Node tree = new FolderNode("project")
                .add(new FileNode("README.md", 4))
                .add(new FolderNode("src")
                        .add(new FileNode("Main.java", 12))
                        .add(new FileNode("Order.java", 30)));

        System.out.println("tree size: " + tree.sizeInKb() + " KB");
    }
}
