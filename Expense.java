
import java.time.LocalDate;
import java.util.UUID;

public class Expense {
    UUID id;
    int amount;
    String item;
    String category;
    LocalDate date;
    String note;


    public Expense() {
        this.id = UUID.randomUUID();
        this.date = LocalDate.now();
    }

    public Expense(int amount, String category, String item, String note) {
        this.amount = amount;
        this.category = category;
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

    public void set_id(UUID id){
        this.id = id;
    }

    public LocalDate get_date() {
        return this.date;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void add_expense(int amount, String category, String item, String note) {
        this.amount = amount;
        this.category = category;
        this.item = item;
        this.note = note;
    }
}
