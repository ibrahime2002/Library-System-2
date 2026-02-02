import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.Optional;

public class Library {
    // --- Fields ---
    private final java.util.List<LibraryItem> items = new java.util.ArrayList<>();
    private final java.util.List<Patron> patrons = new java.util.ArrayList<>();

    // --- Basic Methods ---
    public void addItem(LibraryItem item) { items.add(item); }
    public void addPatron(Patron patron) { patrons.add(patron); }

    public java.util.List<LibraryItem> getItems() { return items; }

    public Optional<LibraryItem> findItem(int id) {
        return items.stream().filter(i -> i.getId() == id).findFirst();
    }
    public Optional<Patron> findPatron(int id) {
        return patrons.stream().filter(p -> p.getId() == id).findFirst();
    }

    // --- SYNCHRONIZED METHODS (Part B Requirement) ---
    // We add 'synchronized' so two threads cannot modify data at the exact same time.
    
    public synchronized boolean checkout(int patronId, int itemId) {
        var p = findPatron(patronId);
        var i = findItem(itemId);
        if (p.isEmpty() || i.isEmpty()) return false;
        return p.get().borrow(i.get()); 
    }

    public synchronized boolean checkin(int itemId) {
        var itemOpt = findItem(itemId);
        if (itemOpt.isEmpty()) return false;
        var item = itemOpt.get();
        var borrower = item.getCheckedOutBy();
        if (borrower != null && borrower.returnItem(item)) return true;
        return item.checkIn(); // safety checkin
    }

    // --- GUI HELPER METHODS ---
    // Instead of printing to console, we return Strings so the GUI can display them.
    
    public String getInventoryString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Inventory ===\n");
        for (LibraryItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        return sb.toString();
    }

    public String getPatronString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Patrons ===\n");
        for (Patron p : patrons) {
            sb.append(p.toString()).append("\n");
            if (!p.getLoans().isEmpty()) {
                sb.append("  Loans:\n");
                for (LibraryItem li : p.getLoans()) {
                    sb.append("   > ").append(li.toString()).append("\n");
                }
            }
        }
        return sb.toString();
    }

    // --- FILE LOADING (Keep exactly as it was in HW3) ---
    public static Library loadLibraryFromFiles(String patron_file, String item_file) {
        Library library = new Library(); 
        try { loadPatrons(patron_file, library); } 
        catch (FileNotFoundException e) { System.err.println("ERROR: " + e.getMessage()); }
        try { loadItems(item_file, library); } 
        catch (FileNotFoundException e) { System.err.println("ERROR: " + e.getMessage()); }
        return library;
    }

    private static void loadPatrons(String filename, Library library) throws FileNotFoundException {
        try (Scanner scanner = new Scanner(new File(filename))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length != 2) continue;
                Patron patron = new Patron(parts[0].trim());
                if (!parts[1].trim().equalsIgnoreCase("y")) patron.setEligibleForCheckout(false);
                library.addPatron(patron);
            }
        }
    }

    private static void loadItems(String filename, Library library) throws FileNotFoundException {
        try (Scanner scanner = new Scanner(new File(filename))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                // Simple parsing logic from HW3
                try {
                    String type = parts[0].trim().toUpperCase();
                    if (type.equals("HARDBACK") && parts.length == 4) 
                        library.addItem(new Hardback(parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim())));
                    else if (type.equals("PAPERBACK") && parts.length == 4)
                        library.addItem(new Paperback(parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim())));
                    else if (type.equals("PERIODICAL") && parts.length == 3)
                        library.addItem(new Periodical(parts[1].trim(), parts[2].trim()));
                    else if (type.equals("BOOK_ON_TAPE") && parts.length == 4)
                        library.addItem(new BookOnTape(parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim())));
                    else if (type.equals("VIDEO") && parts.length == 4)
                        library.addItem(new VideoMedium(parts[1].trim(), Integer.parseInt(parts[2].trim()), parts[3].trim()));
                } catch (Exception e) { /* Skip bad lines */ }
            }
        }
    }
}