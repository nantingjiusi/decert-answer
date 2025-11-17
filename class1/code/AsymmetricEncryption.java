import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;
import java.util.Random;

public class AsymmetricEncryption {
    public static void main(String[] args) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();
        String nickname = "remus";
        String pow = pow(nickname, 4);
        String sign = sign(pow.getBytes(StandardCharsets.UTF_8), privateKey);
        boolean res = verifyKey(pow.getBytes(StandardCharsets.UTF_8), publicKey, sign);
        System.out.println(res);
    }

    public static boolean verifyKey(byte[] data, PublicKey publicKey, String sign) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(data);
        return signature.verify(Base64.getDecoder().decode(sign));
    }
    public static String sign(byte[] data, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(data);
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    private static String pow( String nickname, int zero) {
        Random r = new Random();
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
                    return hexString.toString();
                }
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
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
