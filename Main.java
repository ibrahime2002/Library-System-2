import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        // 1. Load data from files (Ensure patrons.txt and items.txt are in the folder)
        Library lib = Library.loadLibraryFromFiles("patrons.txt", "items.txt");

        // 2. Create the runnable sessions
        // We pass the SAME 'lib' object to both. This is what makes the data shared.
        Runnable session1 = new LibrarySession(lib, "Desk 1");
        Runnable session2 = new LibrarySession(lib, "Desk 2");

        // 3. Create Threads
        Thread desk1 = new Thread(session1);
        Thread desk2 = new Thread(session2);

        // 4. Start Threads
        desk1.start();
        desk2.start();

        // 5. Join (Wait for threads to finish)
        try {
            desk1.join();
            desk2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 6. Final message
        JOptionPane.showMessageDialog(null, "Both desks closed. Library shutting down.");
    }
}