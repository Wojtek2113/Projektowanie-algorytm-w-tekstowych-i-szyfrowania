import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.*;

public class Main {

    private static final String AES = "AES";
    private static final String KEY = "1234567890123456";

    private static String storedLogin = null;
    private static String storedPasswordHash = null;

    private static List<String> encryptedNotes = new ArrayList<>();

    public static String hashPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(password.getBytes());

        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    public static String encrypt(String data) throws Exception {
        SecretKeySpec key = new SecretKeySpec(KEY.getBytes(), AES);
        Cipher cipher = Cipher.getInstance(AES);
        cipher.init(Cipher.ENCRYPT_MODE, key);

        return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes()));
    }

    public static String decrypt(String encrypted) throws Exception {
        SecretKeySpec key = new SecretKeySpec(KEY.getBytes(), AES);
        Cipher cipher = Cipher.getInstance(AES);
        cipher.init(Cipher.DECRYPT_MODE, key);

        byte[] decoded = Base64.getDecoder().decode(encrypted);
        return new String(cipher.doFinal(decoded));
    }

    public static void register() throws Exception {
        storedLogin = "ziut";
        String password = "maslo";
        storedPasswordHash = hashPassword(password);
    }

    public static boolean login(Scanner sc) throws Exception {
        System.out.print("Login: ");
        String login = sc.nextLine();

        System.out.print("Haslo: ");
        String password = sc.nextLine();

        String hash = hashPassword(password);

        return login.equals(storedLogin) && hash.equals(storedPasswordHash);
    }

    public static void addNote(Scanner sc) throws Exception {
        System.out.print("tresc notatki: ");
        String note = sc.nextLine();

        String encrypted = encrypt(note);
        encryptedNotes.add(encrypted);

        System.out.println("zapisano");
    }

    public static void searchNotes(Scanner sc) throws Exception {
        System.out.print("szukane zdanie: ");
        String phrase = sc.nextLine();

        System.out.println("wyniki:");
        for (String enc : encryptedNotes) {
            String note = decrypt(enc);
            if (note.contains(phrase)) {
                System.out.println("- " + note);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            register();

            if (!login(sc)) {
                System.out.println("bledne dane");
                return;
            }

            System.out.println("zalogowano");

            while (true) {
                System.out.println("\n1. Dodaj notatke");
                System.out.println("2. Szukaj");
                System.out.println("3. Wyjscie");

                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        addNote(sc);
                        break;
                    case 2:
                        searchNotes(sc);
                        break;
                    case 3:
                        return;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}