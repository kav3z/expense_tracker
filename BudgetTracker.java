import java.io.IOException;
import java.nio.file.Path;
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
                case 1:
                    // logic to add a new expense
                    System.out.print("item: ");
                    String item = scanner.nextLine();

                    System.out.print("amount: ");
                    int amount = Integer.parseInt(scanner.nextLine());

                    System.out.print("category: ");
                    String category = scanner.nextLine();

                    System.out.print("note: ");
                    String note = scanner.nextLine();

                    manager.add_expense(item, amount, category, note);
                    System.out.println("Added to your expenses");
                    break;

                case 2:
                    // logic to view all expenses
                    List<Expense> all_expense = manager.get_all_expenses();

                    if(all_expense.isEmpty()) {
                        System.out.println("there are no expenses");
                        continue;
                    }

                    System.out.println("here are all your expenses");
                    System.out.println("item - category - amount - note - date");
                    int count = 1;
                    for(Expense expense: all_expense) {
                        System.out.println(count + ". " + expense.item.strip()+ " -" + expense.category + " - " + expense.amount + " -" + expense.note + " - " + expense.date);
                        count+=1;
                    }
                    break;

                case 3:
                    // TODO work on editing an expense
                    break;

                case 4:
                    try{
                        System.out.print("id: ");
                        UUID id = UUID.fromString(scanner.nextLine());

                        manager.delete_expense(id);
                        System.out.println("expense has been deleted");
                    } catch (IllegalArgumentException e) {
                        throw new Exception("You need to pass a valid UUID");
                    }
                    break;

                case 5:
                    // logic to set a monthly budget
                    System.out.print("date(MM-YY): ");
                    String date = scanner.nextLine();

                    System.out.print("limit: ");
                    float limit = Float.parseFloat(scanner.nextLine());

                    manager.create_budget(date, limit);
                    System.out.println("Created budget");
                    break;

                case 6:
                    // logic to view all budget
                    System.out.println("here are all your budgets");
                    List<Budget> all_budget=manager.get_all_budgets();
                    for(Budget budget: all_budget){
                        System.out.println(budget.date + " -> " + budget.limit);
                    }
                    break;

                case 7:
                    System.out.println("Thank you for using Ibukun's Budget Tracker!!!");
                    should_continue=false;
                    break;

                default:
                    System.out.println("Wrong Input!!");
                    break;

            }
            System.out.println();

        }
    }
}
