import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class BudgetManager {
    Path expense_path;
    Path budget_path;
    Scanner scanner = new Scanner(System.in);

    public BudgetManager(Path expense_path, Path budget_path) {
        this.expense_path = expense_path;
        this.budget_path = budget_path;
    }

    public void write_expense_to_file(String item, String category, int amount, String note) throws IOException {
        boolean needs_header = Files.notExists(expense_path) || Files.size(expense_path) == 0;

        try (BufferedWriter writer = Files.newBufferedWriter(
                expense_path,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            if (needs_header) {
                writer.write("id, item, category, amount, note, date");
                writer.newLine();
            }
            Expense new_expense = new Expense();
            new_expense.add_expense(amount, category, item, note);

            if (note.isEmpty()) {
                note = "null";
            }
            writer.write(new_expense.get_id() + ", " + item + ", " + category + ", " + amount + ", " + note + ", " + new_expense.get_date());
            writer.newLine();
        }

    }

    public void create_budget(String date, float limit) throws IOException {
        boolean needs_header = Files.notExists(budget_path) || Files.size(budget_path) == 0;

        try(BufferedWriter writer = Files.newBufferedWriter(
                budget_path,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )){
            if (needs_header) {
                writer.write("date, limit");
                writer.newLine();
            }
            writer.write(date + ", " + limit);
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public void add_expense(String item, int amount, String category, String note) throws Exception {
        // checks if there is a budget for date of the item
        YearMonth current = YearMonth.now();
        List<Budget> budgets = get_all_budgets();
        List<Expense> expenses = get_all_expenses();
        Budget current_budget = null;

        boolean is_budget_available = false;
        for(Budget budget: budgets) {
            if (budget.date.equals(current)) {
                is_budget_available=true;
                current_budget=budget;
                break;
            }
        }


        // checks if there is no budget for the date, throw an exception;
        if (!is_budget_available) {
            throw new Exception("There is no budget for this month. Please add a budget.");
        }

        long sum = 0;
        float budget_limit = current_budget.limit;
        List<Expense> all_expenses_this_month = new ArrayList<>();

        // gets all expenses this month
        for(Expense expense: expenses) {
            YearMonth year_month = YearMonth.from(expense.date);

            if(year_month.equals(current)) {
                all_expenses_this_month.add(expense);
            }
        }

        // gets the total amount of all items this month
        for(Expense expense: all_expenses_this_month) {
            sum+=expense.amount;
        }

        // checks if the expense doesn't pass the budget limit
        if(sum > budget_limit){
            throw new Exception("This monthly budget has been reached");
        }

        write_expense_to_file(item, category, amount, note);


    }

    public void print_introduction_messages() {
        System.out.println("What would you like to do today?");
        System.out.println("1. Add a new expense");
        System.out.println("2. View all Expenses");
        System.out.println("3. Edit an Expense");
        System.out.println("4. Delete an Expense");
        System.out.println("5. Set a Monthly Budget");
        System.out.println("6. View all Budget");
        System.out.println("7. Exit");
        System.out.println();
    }

    public List<Budget> get_all_budgets() throws IOException{
        List<Budget> all_budgets = new ArrayList<>();
        List<String[]> budget_data = new ArrayList<>();

        // Return an empty list if the file hasn't been created yet
        if (Files.notExists(budget_path)) {
            return all_budgets;
        }

        try(BufferedReader reader = Files.newBufferedReader(budget_path)) {
            String line;
            while((line=reader.readLine()) != null) {
                String[] columns = line.split(",");
                budget_data.add(columns);
            }

            for(int i=1; i<budget_data.size(); i++) {
                String date = budget_data.get(i)[0].strip();
                YearMonth final_date = YearMonth.parse(date);

                String limit = budget_data.get(i)[1].strip();
                float final_limit = Float.parseFloat(limit);

                Budget budget = new Budget(final_date, final_limit);
                all_budgets.add(budget);
            }
        }

        return all_budgets;
    }

    public List<Expense> get_all_expenses() throws  IOException {
        List<Expense> all_expenses = new ArrayList<>();
        List<String[]> expense_data = new ArrayList<>();

        // Return an empty list if the file hasn't been created yet
        if (Files.notExists(expense_path) || Files.size(budget_path) == 0) {
            return all_expenses;
        }

        try(BufferedReader reader=Files.newBufferedReader(expense_path)) {
            String line;
            // gets each column from the expense.csv, converts it to an array and stores it in expense_data
            while((line=reader.readLine()) != null) {
                String[] columns = line.split(",");
                expense_data.add(columns);
            }

            for(String[] e: expense_data) {
                // skips the header
                if(e[0].equals("id")){
                    continue;
                }

                UUID id = UUID.fromString(e[0].strip());
                String item = e[1].strip();
                String category = e[2].strip();
                int amount = Integer.parseInt(e[3].strip());
                String note = e[4].strip();
                LocalDate date = LocalDate.parse(e[5].strip());

                Expense expense = new Expense(id, amount, category, date ,item, note);
                all_expenses.add(expense);
            }
        }

        return  all_expenses;
    }

    public void delete_expense(UUID id) throws Exception {
        List<Expense> all_expenses = get_all_expenses();
        Expense selected_expense = null;

        // find the expense
        for(Expense expense:all_expenses) {
            if (expense.id.equals(id)) {
                System.out.println("expense found");
                selected_expense=expense;
            }
        }
        
        if (selected_expense==null) {
            throw new Exception("the specified expense could not be found");
        }

        // removes the expense it from the list
        all_expenses.remove(selected_expense);

        // deletes the expense.csv for complete rewrite
        Files.deleteIfExists(expense_path);

        // overrides the expense file with new data
        for(Expense expense:all_expenses) {
            write_expense_to_file(expense.item, expense.category, expense.amount, expense.note);
        }

    }

    public ExpenseResult find_expense(UUID id) throws Exception {
        List<Expense> all_expenses = get_all_expenses();
        int index = 0;


        // checks if there is an expense available before running a check
        if(all_expenses.isEmpty()) {
            throw new Exception("please add an expense!!");
        }

        for (Expense e : all_expenses) {
            if (e.get_id().equals(id.toString())) {
                return new ExpenseResult(e, index);
            }
            index += 1;
        }

        throw new Exception("expense could not be found");

    }

    public void edit_expense(int index, Expense expense) throws IOException {
        List<Expense> all_expenses = get_all_expenses();
        all_expenses.set(index, expense);

        // deletes the expense.csv for complete rewrite
        Files.deleteIfExists(expense_path);

        // overrides the expense file with new data
        for (Expense e : all_expenses) {
            write_expense_to_file(e.item, e.category, e.amount, e.note);
        }
    }

    public Expense get_expense_input_data() {
        int amount;

        System.out.print("item: ");
        String item = scanner.nextLine();
        System.out.print("amount: ");
        String raw_amount = scanner.nextLine();

        if(raw_amount.isEmpty()) {
            amount=0;
        }else {
            amount=Integer.parseInt(raw_amount);
        }

        System.out.print("category: ");
        String category = scanner.nextLine();
        System.out.print("note: ");
        String note = scanner.nextLine();
        return new Expense(amount, category, item, note);
        }
}
