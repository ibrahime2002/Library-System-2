import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.util.Optional;

public class LibrarySession implements Runnable {
    
    private final Library library;
    private final String deskName;

    public LibrarySession(Library library, String deskName) {
        this.library = library;
        this.deskName = deskName;
    }

    @Override
    public void run() {
        boolean running = true;
        while (running) {
            // 1. Show Menu Dialog
            String menu = "=== Library Menu (" + deskName + ") ===\n" +
                    "1) Inventory\n" +
                    "2) Interface Demo\n" +
                    "3) Patrons\n" +
                    "4) Checkout\n" +
                    "5) Checkin\n" +
                    "6) Toggle Patron Eligibility\n" +
                    "7) Quit\n\n" +
                    "Enter Choice:";

            String input = JOptionPane.showInputDialog(null, menu, deskName, JOptionPane.QUESTION_MESSAGE);

            // Handle "Cancel" or empty input
            if (input == null) {
                running = false;
                break;
            }

            try {
                int choice = Integer.parseInt(input.trim());
                switch (choice) {
                    case 1: // Inventory
                        displayScrollableMessage(library.getInventoryString());
                        break;
                    case 2: // Interface Demo
                        StringBuilder sb = new StringBuilder();
                        for (var item : library.getItems()) {
                            sb.append(String.format("%s (Loan: %d) CheckedOut: %b\n", 
                                item.getTitle(), item.getLoanPeriodDays(), item.isCheckedOut()));
                        }
                        displayScrollableMessage(sb.toString());
                        break;
                    case 3: // Patrons
                        displayScrollableMessage(library.getPatronString());
                        break;
                    case 4: // Checkout
                        doCheckout();
                        break;
                    case 5: // Checkin
                        doCheckin();
                        break;
                    case 6: // Toggle Eligibility
                        doToggleEligibility();
                        break;
                    case 7: // Quit
                        running = false;
                        showMessage("Closing " + deskName);
                        break;
                    default:
                        showMessage("Invalid choice (1-7).");
                }
            } catch (NumberFormatException e) {
                showMessage("Please enter a valid number.");
            }
        }
    }

    // --- GUI Helper Methods ---

    private void doCheckout() {
        String pIdStr = JOptionPane.showInputDialog(null, "Enter Patron ID:", deskName, JOptionPane.QUESTION_MESSAGE);
        if (pIdStr == null) return;
        
        String iIdStr = JOptionPane.showInputDialog(null, "Enter Item ID:", deskName, JOptionPane.QUESTION_MESSAGE);
        if (iIdStr == null) return;

        try {
            int pId = Integer.parseInt(pIdStr);
            int iId = Integer.parseInt(iIdStr);

            // Check specific error conditions for better feedback
            Optional<Patron> p = library.findPatron(pId);
            Optional<LibraryItem> i = library.findItem(iId);

            if (p.isEmpty()) showMessage("FAIL: Patron not found.");
            else if (i.isEmpty()) showMessage("FAIL: Item not found.");
            else if (!p.get().isEligibleForCheckout()) showMessage("FAIL: Patron ineligible.");
            else if (!p.get().canBorrow()) showMessage("FAIL: Max loans reached.");
            else if (i.get().isCheckedOut()) showMessage("FAIL: Item already checked out.");
            else {
                // Attempt synchronized checkout
                boolean success = library.checkout(pId, iId);
                if (success) showMessage("SUCCESS: " + i.get().getTitle() + " checked out to " + p.get().getName());
                else showMessage("FAIL: Checkout failed (Race condition or other error).");
            }
        } catch (NumberFormatException e) {
            showMessage("Invalid ID format.");
        }
    }

    private void doCheckin() {
        String iIdStr = JOptionPane.showInputDialog(null, "Enter Item ID to Checkin:", deskName, JOptionPane.QUESTION_MESSAGE);
        if (iIdStr == null) return;

        try {
            int iId = Integer.parseInt(iIdStr);
            boolean success = library.checkin(iId);
            if (success) showMessage("SUCCESS: Item returned.");
            else showMessage("FAIL: Checkin failed (Item not found or not checked out).");
        } catch (NumberFormatException e) {
            showMessage("Invalid ID format.");
        }
    }

    private void doToggleEligibility() {
        String pIdStr = JOptionPane.showInputDialog(null, "Enter Patron ID:", deskName, JOptionPane.QUESTION_MESSAGE);
        if (pIdStr == null) return;
        try {
            int pId = Integer.parseInt(pIdStr);
            Optional<Patron> p = library.findPatron(pId);
            if (p.isPresent()) {
                boolean newStatus = !p.get().isEligibleForCheckout();
                p.get().setEligibleForCheckout(newStatus);
                showMessage("Patron " + p.get().getName() + " eligibility set to: " + newStatus);
            } else {
                showMessage("Patron not found.");
            }
        } catch (NumberFormatException e) {
            showMessage("Invalid ID format.");
        }
    }

    // Helper to show simple popups
    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(null, msg, deskName, JOptionPane.INFORMATION_MESSAGE);
    }

    // Helper to show long text (like inventory) in a scrollable window
    private void displayScrollableMessage(String message) {
        JTextArea textArea = new JTextArea(20, 50);
        textArea.setText(message);
        textArea.setEditable(false);
        textArea.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(textArea);
        JOptionPane.showMessageDialog(null, scrollPane, deskName, JOptionPane.INFORMATION_MESSAGE);
    }
}