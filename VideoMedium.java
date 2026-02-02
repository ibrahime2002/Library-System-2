public class VideoMedium extends LibraryItem {

    private final int totalMinutes;
    private final String rating;

    public VideoMedium(String title, int totalMinutes, String rating) {
        super(title);
        this.totalMinutes = totalMinutes;

        if ("G".equals(rating)) {
            this.rating = "G";
        } else {
            // Check if the rating was *not* "PG"
            if (!"PG".equals(rating)) {
                // Print the required warning!
                System.err.printf("WARNING: Invalid video rating '%s'. Normalizing to 'PG'.%n", rating);
            }
            this.rating = "PG";
        }
    }

    @Override
    public int getLoanPeriodDays() {
        return 7;
    }

    // --- Getters ---
    public int getTotalMinutes() {
        return totalMinutes;
    }

    public String getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" [%s, %d min]", rating, totalMinutes);
    }
}