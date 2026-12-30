import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class BudgetTracker {

    public static void main(String[] args) throws Exception {
        Path budget_path = Path.of("data/budget.csv");
        Path expense_path = Path.of("data/expenses.csv");
        Scanner scanner = new Scanner(System.in);
        BudgetManager manager = new BudgetManager(expense_path, budget_path);
        boolean should_continue = true;

        System.out.println("===Welcome to Ibukun's Budget Tracker===");
        // prints out the introduction message with all the options
        manager.print_introduction_messages();

        while(should_continue) {
            System.out.print("input: ");
            int option = Integer.parseInt(scanner.nextLine());

            switch(option) {
                case 1 -> {
                    // logic to add a new expense
                    Expense expense = manager.get_expense_input_data();

                    manager.add_expense(expense.getItem(), expense.getAmount(), expense.getCategory(), expense.getNote());
                    System.out.println("Added to your expenses");
                }

                case 2 -> {
                    // logic to view all expenses
                    List<Expense> all_expense = manager.get_all_expenses();

                    if (all_expense.isEmpty()) {
                        System.out.println("there are no expenses");
                        continue;
                    }

                    System.out.println("here are all your expenses");
                    System.out.println("item - category - amount - note - date");
                    int count = 1;
                    for (Expense expense : all_expense) {
                        System.out.println(count + ". " + expense.item.strip() + " -" + expense.category + " - " + expense.amount + " -" + expense.note + " - " + expense.date);
                        count += 1;
                    }
                }

                case 3 -> {
                    int amount;
                    String category;
                    String item;
                    String note;

                    System.out.print("id: ");
                    UUID id = UUID.fromString(scanner.nextLine());

                    ExpenseResult result = manager.find_expense(id);

                    Expense expense = manager.get_expense_input_data();

                    if(expense.getAmount()==0) {
                        amount = result.expense.getAmount();
                    } else {
                        amount = expense.getAmount();
                    }

                    if(expense.getCategory().isEmpty()) {
                        category = result.expense.getCategory();
                    } else {
                        category = expense.getCategory();
                    }

                    if(expense.getItem().isEmpty()) {
                        item = result.expense.getItem();
                    } else {
                        item = expense.getItem();
                    }

                    if(expense.getNote().isEmpty()) {
                        note = result.expense.getNote();
                    } else {
                        note = expense.getNote();
                    }

                    Expense new_expense = new Expense(
                            id,
                            amount,
                            category,
                            result.expense.get_date(),
                            item,
                            note
                    );

                    manager.edit_expense(result.getIndex(), new_expense);
                }

                case 4 -> {
                    // logic on deleting an expense
                    try {
                        System.out.print("id: ");
                        UUID id = UUID.fromString(scanner.nextLine());

                        manager.delete_expense(id);
                        System.out.println("expense has been deleted");
                    } catch (IllegalArgumentException e) {
                        throw new Exception("You need to pass a valid UUID");
                    }
                }

                case 5 -> {
                    // logic to set a monthly budget
                    System.out.print("date(MM-YY): ");
                    String date = scanner.nextLine();

                    System.out.print("limit: ");
                    float limit = Float.parseFloat(scanner.nextLine());

                    manager.create_budget(date, limit);
                    System.out.println("Created budget");
                }

                case 6 -> {
                    // logic to view all budget
                    System.out.println("here are all your budgets");
                    List<Budget> all_budget = manager.get_all_budgets();
                    for (Budget budget : all_budget) {
                        System.out.println(budget.date + " -> " + budget.limit);
                    }
                }

                case 7 -> {
                    System.out.println("Thank you for using Ibukun's Budget Tracker!!!");
                    should_continue = false;
                }

                default -> System.out.println("Wrong Input!!");
            }
            System.out.println();
        }
    }
}
