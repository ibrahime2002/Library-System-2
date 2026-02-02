public class Patron {
    private static int NEXT_ID = 1;
    private static final int MAX_LOANS = 3;

    private final int id;
    private final String name;
    private final java.util.List<LibraryItem> loans = new java.util.ArrayList<>();
    //add new field with default true value
    private boolean eligibleForCheckout = true;

    public Patron(String name) { this.id = NEXT_ID++; this.name = name; }
    public int getId() { return id; }
    public String getName() { return name; }
    public java.util.List<LibraryItem> getLoans() { return loans; }
    public boolean canBorrow() { return loans.size() < MAX_LOANS; }

    // add the getter for the new field
    public boolean isEligibleForCheckout(){
        return eligibleForCheckout;
    }

    // add the setter for the new field
    public void setEligibleForCheckout(boolean eligible){
        this.eligibleForCheckout = eligible;
    }

    public boolean borrow(LibraryItem item) {
        // modify borrow to check eligibility first
        if(!isEligibleForCheckout()) {return false;}
        if (!canBorrow()) return false;
        if (item.checkOut(this)) { loans.add(item); return true; }
        return false;
    }

    public boolean returnItem(LibraryItem item) {
        if (loans.contains(item) && item.checkIn()) { loans.remove(item); return true; }
        return false;
    }

    @Override
    public String toString() {
        // Added eligibility status to the toString for easier debugging
        String status = eligibleForCheckout ? "ELIGIBLE" : "NOT ELIGIBLE";
        return String.format("Patron #%d %s (loans: %d) [%s]", 
                             id, name, loans.size(), status);
    }



}
