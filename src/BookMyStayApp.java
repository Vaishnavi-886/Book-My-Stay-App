import java.util.*;

// ================= UC2 =================
abstract class Room {
    String type;
    int price;

    Room(String type, int price) {
        this.type = type;
        this.price = price;
    }

    abstract void display();
}

class SingleRoom extends Room {
    SingleRoom() { super("Single", 1000); }
    void display() { System.out.println("Single Room - ₹" + price); }
}

class DoubleRoom extends Room {
    DoubleRoom() { super("Double", 2000); }
    void display() { System.out.println("Double Room - ₹" + price); }
}

class SuiteRoom extends Room {
    SuiteRoom() { super("Suite", 5000); }
    void display() { System.out.println("Suite Room - ₹" + price); }
}

// ================= UC3 =================
class Inventory {
    HashMap<String, Integer> map = new HashMap<>();

    Inventory() {
        map.put("Single", 2);
        map.put("Double", 2);
        map.put("Suite", 1);
    }

    boolean isAvailable(String type) {
        return map.getOrDefault(type, 0) > 0;
    }

    void reduce(String type) {
        map.put(type, map.get(type) - 1);
    }

    void increase(String type) {
        map.put(type, map.get(type) + 1);
    }

    void display() {
        System.out.println("\nInventory:");
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }
    }
}

// ================= UC5 =================
class Reservation {
    String name;
    String type;
    int priority;

    Reservation(String n, String t) {
        name = n;
        type = t;
        priority = 0;
    }

    Reservation(String n, String t, int p) {
        name = n;
        type = t;
        priority = p;
    }
}

// ================= UC6–UC12 =================
class BookingSystem {

    Queue<Reservation> queue = new LinkedList<>();              // UC5
    PriorityQueue<Reservation> priorityQueue =
            new PriorityQueue<>((a, b) -> b.priority - a.priority); // UC11

    Set<String> allocated = new HashSet<>();                   // UC6
    Map<String, Set<String>> allocationMap = new HashMap<>();  // UC6

    Stack<String> cancelled = new Stack<>();                   // UC10
    List<String> history = new ArrayList<>();                  // UC8
    Map<String, Integer> report = new HashMap<>();             // UC8

    Inventory inventory;
    int id = 1;

    BookingSystem(Inventory i) {
        inventory = i;
    }

    // UC5
    void addRequest(String name, String type) {
        queue.add(new Reservation(name, type));
    }

    // UC11
    void addPriority(String name, String type, int p) {
        priorityQueue.add(new Reservation(name, type, p));
    }

    // UC6
    void process() {
        while (!priorityQueue.isEmpty()) allocate(priorityQueue.poll());
        while (!queue.isEmpty()) allocate(queue.poll());
    }

    // UC6 Core
    void allocate(Reservation r) {

        // UC9 Validation
        if (!inventory.map.containsKey(r.type)) {
            System.out.println("Invalid Room Type!");
            return;
        }

        if (inventory.isAvailable(r.type)) {

            String roomId = r.type.substring(0, 2).toUpperCase() + id++;

            allocated.add(roomId);

            allocationMap.putIfAbsent(r.type, new HashSet<>());
            allocationMap.get(r.type).add(roomId);

            inventory.reduce(r.type);

            history.add("Booked: " + r.name + " -> " + roomId);

            report.put(r.type, report.getOrDefault(r.type, 0) + 1);

            System.out.println("Confirmed: " + r.name + " -> " + roomId);

        } else {
            System.out.println("No rooms for " + r.name);
        }
    }

    // UC10
    void cancel(String roomId, String type) {
        if (allocated.contains(roomId)) {
            allocated.remove(roomId);
            allocationMap.get(type).remove(roomId);
            cancelled.push(roomId);
            inventory.increase(type);

            history.add("Cancelled: " + roomId);

            System.out.println("Cancelled: " + roomId);
        }
    }

    // UC8
    void showHistory() {
        System.out.println("\nHistory:");
        for (String h : history) System.out.println(h);
    }

    // UC8
    void showReport() {
        System.out.println("\nReport:");
        for (Map.Entry<String, Integer> e : report.entrySet()) {
            System.out.println(e.getKey() + " booked: " + e.getValue());
        }
    }
}

// ================= UC1 =================
public class BookMyStayApp {
    public static void main(String[] args) {

        System.out.println("=== Book My Stay App v1.0 ===");

        // UC2
        Room r1 = new SingleRoom();
        Room r2 = new DoubleRoom();
        Room r3 = new SuiteRoom();

        r1.display();
        r2.display();
        r3.display();

        // UC3
        Inventory inv = new Inventory();

        // UC4 (Search)
        System.out.println("\nAvailable Rooms:");
        inv.display();

        // UC5–UC12
        BookingSystem bs = new BookingSystem(inv);

        bs.addRequest("Alice", "Single");
        bs.addRequest("Bob", "Double");

        bs.addPriority("VIP", "Suite", 10);

        bs.process();

        bs.cancel("SI1", "Single");

        bs.showHistory();
        bs.showReport();

        inv.display();
    }
}