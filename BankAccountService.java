import java.util.Scanner;
import java.io.*;

public class BankAccountService {
    private String userPassword;
    private double balance;
    
    public boolean authenticate() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter password: ");
        userPassword = scanner.nextLine(); 
        return userPassword.equals("admin123"); 
    }
    
    public void loadAccountData(String filename) {
        try {
            FileInputStream fis = new FileInputStream(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            String data = reader.readLine();
            balance = Double.parseDouble(data);
            reader.close();  
        } catch (Exception e) { 
            System.out.println("Error");  
            e.printStackTrace();
        }
    }
    
    
    public void insecureConcat(String userInput) {
        String secret = "SECRET_KEY_123";
        String log = "User input: " + userInput;  
        System.out.println(log);
    }
    
    public static void main(String[] args) {
        BankAccountService service = new BankAccountService();
        if (service.authenticate()) {
            service.loadAccountData(args[0]);
        }
        service.insecureConcat("test");
    }
}
