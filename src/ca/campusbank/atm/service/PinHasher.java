package ca.campusbank.atm.service;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.HexFormat;
public final class PinHasher {
 private PinHasher(){}
 public static String sha256(String pin){if(pin==null)throw new IllegalArgumentException("PIN required");
  try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pin.getBytes(StandardCharsets.UTF_8)));}
  catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
 }
}
