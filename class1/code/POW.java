import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Random;

public class POW {


    public static void main(String[] args) {
        Random r = new Random();

        String nickname = "remus";
        long start = System.currentTimeMillis();
        pow(r, nickname, start, 4);
        pow(r, nickname, start, 5);
    }

    private static void pow(Random r, String nickname, long start, int zero) {
        while (true) {
            double nonce = r.nextDouble();
            String nn = nickname + nonce;
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hash = digest.digest(nn.getBytes(StandardCharsets.UTF_8));
                StringBuilder hexString = new StringBuilder();
                for (byte b : hash) {
                    String hex = Integer.toHexString(0xff & b);
                    if (hex.length() == 1) hexString.append('0');
                    hexString.append(hex);
                }
                if (verify(hexString, zero)) {
                    long end = System.currentTimeMillis();
                    printRes(nn, hexString, end, start, zero);
                    return;
                }
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private static void printRes(String nn, StringBuilder hexString, long end, long start, int zero) {
        System.out.println(zero + "个0的pow结果已经解出");
        System.out.println("hash内容:" + nn);
        System.out.println("hash值:" + hexString);
        System.out.println("花费时间:" + (end - start));
    }

    private static boolean verify(StringBuilder hexString, int zero) {
        int res = 0;
        for (int i = 0; i < hexString.length(); i++) {
            if (zero == res) {
                return true;
            }
            char c = hexString.charAt(i);
            if (c == '0') {
                res += 1;
            } else {
                break;
            }
        }
        return false;
    }


}
