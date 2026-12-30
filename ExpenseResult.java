import java.time.LocalDate;

public class ExpenseResult {
    int index;
    Expense expense;

    public ExpenseResult(Expense expense, int index) {
        this.expense = expense;
        this.index = index;
    }

    public Expense getExpense() {
        return expense;
    }

    public void setExpense(Expense expense) {
        this.expense = expense;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
}


