Project: HW4 Library System (GUI & Concurrency)
Author: Muhammad Ibrahime

------------------------------------------------------------------------
1. GUI Implementation
------------------------------------------------------------------------
I replaced all console-based I/O (System.out/Scanner) with Java Swing 
dialogs using the `javax.swing.JOptionPane` class.

- Input: I used `JOptionPane.showInputDialog` to capture menu choices 
  and IDs from the user.
- Output: I used `JOptionPane.showMessageDialog` to display status 
  updates (e.g., "Checkout Success") and error messages.
- Lists: For the "Inventory" and "Patrons" lists, I wrapped a 
  `JTextArea` inside a `JScrollPane`. This allows long lists of data 
  to be viewed in a scrollable popup window without cutting off text.

------------------------------------------------------------------------
2. Threading & Concurrency
------------------------------------------------------------------------
To simulate two active checkout desks:
- I created a class `LibrarySession` that implements the `Runnable` 
  interface. This class contains the menu loop logic.
- In `Main.java`, I created one single `Library` object instance.
- I passed this single `Library` object to two separate `LibrarySession` 
  instances ("Desk 1" and "Desk 2").
- I wrapped these sessions in `Thread` objects and started them. 
  This causes two separate menu windows to appear simultaneously.

------------------------------------------------------------------------
3. Synchronization & Shared Data
------------------------------------------------------------------------
Since both threads access the same `Library` object, there was a risk 
of race conditions (e.g., two desks checking out the same item at the 
exact same time).

To fix this, I added the `synchronized` keyword to the critical methods 
in `Library.java`:
- `public synchronized boolean checkout(...)`
- `public synchronized boolean checkin(...)`

This ensures that only one thread can execute these methods at a time, 
maintaining data consistency.

------------------------------------------------------------------------
4. Assumptions & Testing
------------------------------------------------------------------------
- I verified the system by running the program and seeing two dialog 
  windows appear.
- I checked out an item in the "Desk 1" window.
- I immediately checked the "Inventory" in the "Desk 2" window and 
  confirmed the item was marked as [OUT].
- The program assumes `patrons.txt` and `items.txt` are present in 
  the root directory.