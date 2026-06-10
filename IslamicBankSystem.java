import java.io.*; //file handling
import java.util.ArrayList;
import java.util.Scanner;
// import java.util.*;
// ===== Interface =====
interface Zakat {
   void calculateZakat();
}

// ===== Abstract Class =====
abstract class Account {

    private String name;
    private int accountNumber;
    protected double balance;
    protected static final double MIN_BALANCE = 500;

    public Account(String name, int accountNumber, double balance) {
        this.name = name;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getName() {

        return name;
    }

    public int getAccountNumber() {

        return accountNumber;
    }

    public double getBalance() {

        return balance;
    }

    public abstract void deposit(double amount);

    public abstract void withdraw(double amount);

    public abstract void calculateProfit();
}

// ===== Child Class =====
class SavingsAccount extends Account implements Zakat {

    private double totalDeposited;
    private double totalWithdrawn;
    private double totalProfit;

    public SavingsAccount(String name, int accountNumber, double balance) {
        super(name, accountNumber, balance);
        totalDeposited = balance; // initial deposit
        totalWithdrawn = 0;
        totalProfit = 0;
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid Amount! Deposit must be positive.");
            return;
        }
        if (amount > 1000000) {
            System.out.println("Deposit limit exceeded!");
            return;
        }
        balance += amount;
        totalDeposited += amount;
        System.out.println("Deposit Successful! Current Balance: " + balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid Amount! Withdraw must be positive.");
            return;
        }
        if (amount > balance) {
            System.out.println("Insufficient Balance!");
            return;
        }
        if ((balance - amount) < MIN_BALANCE) {
            System.out.println("Cannot withdraw. Minimum balance of 500 required!");
            return;
        }
        balance -= amount;
        totalWithdrawn += amount;
        System.out.println("Withdraw Successful! Current Balance: " + balance);
    }

    @Override
    public void calculateProfit() {
        if (balance <= 0) {
            System.out.println("No profit added. Balance is zero.");
            return;
        }
        double profit = balance * 0.04;
        balance += profit;
        totalProfit += profit;
        System.out.println("Profit Added: " + profit + " Current Balance: " + balance);
    }

    @Override
    public void calculateZakat() {
        if (balance < 20000) {
            System.out.println("Balance below Nisab (Required: 20000). No Zakat.");
            return;
        }
        double zakat = balance * 0.025;
        System.out.println("Zakat: " + zakat);
    }

    public void display() {
        System.out.println("\nName: " + getName());
        System.out.println("Account Number: " + getAccountNumber());
        System.out.println("Total Deposited: " + totalDeposited);
        System.out.println("Total Withdrawn: " + totalWithdrawn);
        System.out.println("Total Profit Added: " + totalProfit);
        System.out.println("Remaining Balance: " + getBalance());
        System.out.println("---------------------------");
    }
}

// ===== Main Class =====
public class IslamicBankSystem {

    // Save Accounts to File
    public static void saveAccounts(ArrayList<SavingsAccount> accounts) {
        try {
            FileWriter fw = new FileWriter("accounts.txt");

            for (SavingsAccount acc : accounts) {
                fw.write(acc.getName() + "," +
                        acc.getAccountNumber() + "," +
                        acc.getBalance() + "\n");
            }

            fw.close();

        } catch (IOException e) {
            System.out.println("Error Saving File!");
        }
    }

    // Load Accounts from File
    public static void loadAccounts(ArrayList<SavingsAccount> accounts) {

        try {
            File file = new File("accounts.txt");

            if (!file.exists()) {
                return;
            }

            Scanner fileReader = new Scanner(file);

            while (fileReader.hasNextLine()) {

                String line = fileReader.nextLine();
                String[] data = line.split(",");

                String name = data[0];
                int accNo = Integer.parseInt(data[1]);
                double balance = Double.parseDouble(data[2]);

                accounts.add(new SavingsAccount(name, accNo, balance));
            }

            fileReader.close();

        } catch (Exception e) {
            System.out.println("Error Loading File!");
        }
    }


    public static void main(String[] args) {
        boolean accountCreated = false;
        Scanner input = new Scanner(System.in);
        ArrayList<SavingsAccount> accounts = new ArrayList<>();
        loadAccounts(accounts);
        int choice;

        do {
                System.out.println("\n===== Islamic Bank System =====");
                if (!accountCreated) {
                    System.out.println("1. Create Account");
                }
                System.out.println("2. Deposit"+"\n3. Withdraw"+"\n4. Add Profit"+"\n5. Calculate Zakat"+"\n6. Display All Accounts"+"\n7. Search Account"+"\n8. Exit");
                System.out.print("Enter Choice: ");
                choice = input.nextInt();

            // Force account creation first
            if (accounts.isEmpty() && choice != 1 && choice != 7) {
                System.out.println("No account exists. Please create an account first!");
                continue; // repeat menu
            }

            try {
                switch (choice) {

                    // ===== Create Account =====
                    case 1:
                        if (accountCreated && choice==1){
                            System.out.println("Invalid Choice!");
                            continue;
                        }
                        input.nextLine();
                        System.out.print("Enter Name: ");
                        String name = input.nextLine();

                        System.out.print("Enter Account Number: ");
                        int accNo = input.nextInt();

                        boolean duplicate = false;
                        for (SavingsAccount acc : accounts) {
                            if (acc.getAccountNumber() == accNo) {
                                duplicate = true;
                                break;
                            }
                        }
                        if (duplicate) {
                            System.out.println("Account Number Already Exists!");
                            break;
                        }
                        double bal;
                        do {
                            System.out.print("Enter Initial Balance (Minimum 500): ");
                            bal = input.nextDouble();
                            if (bal < 500) {
                                System.out.println("Initial balance must be at least 500!");
                            }
                        }
                        while (bal < 500);

                        accounts.add(new SavingsAccount(name, accNo, bal));
                        saveAccounts(accounts);
                        System.out.println("\nAccount Created Successfully!");

                        System.out.println("\n====Account Details====");
                        System.out.println("Name: " + name);
                        System.out.println("Account Number: " + accNo);
                        System.out.println("Balance: " + bal);
                        accountCreated = true;

                        break;

                    // ===== Deposit =====
                    case 2:
                        System.out.print("Enter Account Number: ");
                        accNo = input.nextInt();
                        boolean foundDeposit = false;
                        for (SavingsAccount acc : accounts) {
                            if (acc.getAccountNumber() == accNo) {
                                System.out.print("Enter Deposit Amount: ");
                                double amount = input.nextDouble();
                                acc.deposit(amount);
                                foundDeposit = true;
                                saveAccounts(accounts);
                                break;
                            }
                        }
                        if (!foundDeposit) {
                            System.out.println("Account Number Not Found!");
                        }
                        break;

                    // ===== Withdraw =====
                    case 3:
                        System.out.print("Enter Account Number: ");
                        accNo = input.nextInt();
                        boolean foundWithdraw = false;
                        for (SavingsAccount acc : accounts) {
                            if (acc.getAccountNumber() == accNo) {
                                System.out.print("Enter Withdraw Amount: ");
                                double amount = input.nextDouble();
                                acc.withdraw(amount);
                                foundWithdraw = true;
                                saveAccounts(accounts);
                                break;
                            }
                        }
                        if (!foundWithdraw) {
                            System.out.println("Account Number Not Found!");
                        }
                        break;

                    // ===== Add Profit =====
                    case 4:
                        for (SavingsAccount acc : accounts) {
                            acc.calculateProfit();
                            saveAccounts(accounts);
                        }
                        break;

                    // ===== Calculate Zakat =====
                    case 5:
                        for (SavingsAccount acc : accounts) {
                            acc.calculateZakat();
                        }
                        break;

                    // ===== Display All Accounts =====
                    case 6:
                        if (accounts.isEmpty()) {
                            System.out.println("No Accounts Available!");
                        } else {
                            for (SavingsAccount acc : accounts) {
                                acc.display();
                            }
                        }
                        break;
                    case 7:
                        System.out.print("Enter Account Number: ");
                        accNo = input.nextInt();
                        boolean found = false;
                        for(SavingsAccount acc : accounts) {
                            if(acc.getAccountNumber() == accNo) {
                                acc.display();
                                found = true;
                                break;
                            }
                        }
                        if (!found){
                            System.out.println("Account Number Not Found!");
                        }
                        break;
                    case 8:
                        System.out.println("Thank You for Using Islamic Bank System!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } catch (Exception e) {
                System.out.println("Invalid Input!");
                input.nextLine();
            }

        } while (choice != 8);

        input.close();
    }
}