
import java.time.LocalDate;
import java.util.UUID;

public class Expense {
    UUID id;
    int amount;
    String item;
    String category;
    LocalDate date;
    String note;

    public Expense(){
        this.date = LocalDate.now();
        this.id = UUID.randomUUID();
    }

    public Expense(int amount, String category, LocalDate date, String item, String note) {
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.item = item;
        this.note = note;
    }

    public Expense(UUID id, int amount, String category, LocalDate date, String item, String note) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.item = item;
        this.note = note;
    }

    public String get_id() {
        return this.id.toString();
    }

    public String get_date() {
        return this.date.toString();
    }

    public void add_expense(int amount, String category, String item, String note) {
        this.amount = amount;
        this.category = category;
        this.item = item;
        this.note = note;
    }
}
