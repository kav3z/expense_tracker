import java.time.YearMonth;

public class Budget {
    YearMonth date;
    float limit;

    public Budget(YearMonth date, float limit) {
        this.date = date;
        this.limit = limit;
    }

    @Override
    public String toString() {
        return "Budget{" +
                "date=" + date +
                ", limit=" + limit +
                '}';
    }

    public YearMonth getDate() {
        return date;
    }

    public float getLimit() {
        return limit;
    }
}
