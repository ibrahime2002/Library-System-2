/* extended libraryitem to avoid importing unnecessary features
such as number of pages in the Book class, and then I would have to,
zero the number of pages in the super constructor.
I rather extended library item which was short of the author attrubute,
but that can be easily added here, and I preferred it.
*/
public class BookOnTape extends LibraryItem {

    // --- FIX: Fields must be final as per prompt ---
    private final int totalMinutes;
    private final String author;

    public BookOnTape(String title, String author, int totalMinutes) {
        super(title);
        this.author = author;
        this.totalMinutes = totalMinutes;
    }

    public String getAuthor() {
        return author;
    }

    // --- FIX: Getter name was 'totalMinutes()', must be 'getTotalMinutes()' ---
    public int getTotalMinutes() {
        return totalMinutes;
    }

    @Override
    public int getLoanPeriodDays() {
        return 14;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" by %s (%d min)", author, totalMinutes);
    }
}