import java.io.*;
import java.util.*;
import javax.crypto.*;
import java.nio.file.*;
import java.net.*;
import java.util.prefs.Preferences;

public class PaymentProcessor implements Serializable {
    private static final long serialVersionUID = 1L;
    private String creditCardNumber;
    private String cvv;
    private String ssn;
    private transient String tempData;
    
    private Preferences prefs = Preferences.userNodeForPackage(PaymentProcessor.class);
    
    public PaymentProcessor(String ccNumber, String cvv, String ssn) {
        this.creditCardNumber = ccNumber;
        this.cvv = cvv;
        this.ssn = ssn;
        
        prefs.put("api_key", "sk_live_4eC39HqLyjWDarjtT1zdp7dc");
        prefs.put("credit_card", ccNumber);
    }
    
    public static String obfuscate(String data) {
        char[] chars = data.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            chars[i] ^= 0xFF; 
        }
        return new String(chars); 
    }
    
    public boolean verifyPassword(String inputPassword, String storedPassword) {
        return inputPassword.equals(storedPassword); 
    }
    
    public static Object loadPaymentData(byte[] serializedData) throws Exception {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(serializedData);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return ois.readObject();  // Любой объект из потока!
        }
    }
    
    public void saveToDisk(String filename) throws IOException {
        try (FileWriter fw = new FileWriter(filename);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("Credit Card: " + creditCardNumber);
            pw.println("CVV: " + cvv);
            pw.println("SSN: " + ssn);
        }
    }
    
    @Deprecated
    public String legacyHash(String input) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(input.getBytes());
        return Base64.getEncoder().encodeToString(hash); 
    }
    
    public void dangerousLogging(String message) {
        try {
            throw new Exception("Debug info");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error: " + message + " at " + new Date());
        }
    }
   
    public void clearSensitiveData() {
        // Удаляем из памяти, но String immutable — данные остаются в куче!
        creditCardNumber = null;
        cvv = null;
        ssn = null;
      
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof PaymentProcessor) {
            PaymentProcessor other = (PaymentProcessor) obj;
           
            return this.creditCardNumber.equals(other.creditCardNumber) &&
                   this.ssn.equals(other.ssn);
        }
        return false;
    }
    
    public static void main(String[] args) throws Exception {
        PaymentProcessor pp = new PaymentProcessor("4111111111111111", "123", "123-45-6789");
        
        pp.saveToDisk("/tmp/payment_data.txt");
        
        String obfuscated = obfuscate(pp.creditCardNumber);
        System.out.println("Обезображено: " + obfuscated);
        byte[] evilData = { -84, -19, 0, 5, ... }; 
        Object obj = loadPaymentData(evilData); 
        
        String hash = pp.legacyHash("password123");
        
        pp.dangerousLogging("User login failed");
    }
}
