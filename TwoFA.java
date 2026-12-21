import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

public class TwoFA {

    static String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    // Make a random 16-letter secret key
    public static String newKey() {
        SecureRandom rand = new SecureRandom();
        String key = "";
        for (int i = 0; i < 16; i++) {
            key = key + CHARS.charAt(rand.nextInt(32));
        }
        return key;
    }

    // Check if the 6-digit code matches Google Authenticator
    public static boolean verify(String key, String userCode) {
        if (userCode == null || userCode.length() != 6) return false;
        try {
            int code = Integer.parseInt(userCode);
            long step = System.currentTimeMillis() / 30000;
            // Check previous, current, and next 30-second window
            for (long i = -1; i <= 1; i++) {
                if (makeCode(key, step + i) == code) return true;
            }
        } catch (Exception e) {}
        return false;
    }

    // Standard TOTP math (HmacSHA1)
    static int makeCode(String key, long step) throws Exception {
        byte[] keyBytes = decodeBase32(key);
        byte[] timeBytes = new byte[8];
        for (int i = 7; i >= 0; i--) {
            timeBytes[i] = (byte) (step & 0xFF);
            step = step >> 8;
        }

        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(keyBytes, "HmacSHA1"));
        byte[] hash = mac.doFinal(timeBytes);

        int offset = hash[hash.length - 1] & 0x0F;
        int num = ((hash[offset] & 0x7F) << 24)
                | ((hash[offset + 1] & 0xFF) << 16)
                | ((hash[offset + 2] & 0xFF) << 8)
                | (hash[offset + 3] & 0xFF);

        return num % 1000000;
    }

    // Convert Base32 key text into bytes
    static byte[] decodeBase32(String text) {
        text = text.toUpperCase().replace(" ", "");
        byte[] out = new byte[text.length() * 5 / 8];
        int buffer = 0, bits = 0, pos = 0;

        for (int i = 0; i < text.length(); i++) {
            int val = CHARS.indexOf(text.charAt(i));
            if (val < 0) continue;
            buffer = (buffer << 5) | val;
            bits = bits + 5;
            if (bits >= 8) {
                out[pos++] = (byte) ((buffer >> (bits - 8)) & 0xFF);
                bits = bits - 8;
            }
        }
        return out;
    }
}